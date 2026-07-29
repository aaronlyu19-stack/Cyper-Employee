package cn.caijiajia.lendengine.service.lend.light;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bankgateway.common.req.GetAvailableStagesReq;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.lendengine.bo.AssetSupportStageBo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.SwitchConfigService;
import cn.caijiajia.lendengine.lendcommonservice.service.input.InputKeysService;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitInput;
import cn.caijiajia.lendengine.service.availablelimit.IAvailableLimitService;
import cn.caijiajia.lendengine.service.lend.bo.LightSortSparklingResult;
import cn.caijiajia.lendengine.service.lend.v3.LendConcurrentService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import cn.caijiajia.lendengine.service.logmonitor.LogMonitorService;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.service.lend.light.LightRouteConstants.*;

/**
 * 轻资产头寸处理服务
 *
 * @author fuxiaofei
 * at 2022/5/18 3:25 下午
 */
@Slf4j
@Service
public class LightLendFunctionService {

    @Autowired
    private LcConfigs lcConfigs;

    @Autowired
    private TcInputMySqlSalveService tcInputMySqlService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private LendConcurrentService lendConcurrentService;

    @Autowired
    @Qualifier("asyncThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private IAvailableLimitService availableLimitService;

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private InputKeysService inputKeysService;

    @Autowired
    private Configs configs;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private FundConfigService fundConfigService;

    public Map<String, Integer> bankTcStatus() {
        List<FundsPartner> fundsPartners = lcConfigs.getFundsPartnerConfig().values().stream()
                .filter(fundsPartner -> AssetAttributeEnum.LIGNT_ASSET.getCode().equals(fundsPartner.getAssetsAttribute()))
                .filter(FundsPartner::isTotalSwitch)
                .filter(fundsPartner -> {
                    FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(fundsPartner.getBankCode(), fundsPartner.getAssetId());
                    return Optional.ofNullable(lendConfig)
                            .map(rule -> LightRouteConstants.LOAN_STATUS.equals(rule.getFundBasicConfigModule().getLoanStatus()))
                            .orElse(false);
                })
                .collect(Collectors.toList());
        Map<String, Integer> fundTcStatus = new HashMap<>(16);
        // 资金配置中心配置的头寸额
        Map<String, String> tcLightAssetMap = Optional.ofNullable(lcConfigs.getTcLightAssetMap()).orElseGet(HashMap::new);

        // 资方当前实时放款额
        Map<String, Map<String, String>> tcAssetInfoValue = tcInputMySqlService.getTcAssetInfoValue(true);
        Map<String, Integer> todayLendTotalAmountByAssetId = new HashMap<>();
        if (tcAssetInfoValue != null && !tcAssetInfoValue.isEmpty()) {
            todayLendTotalAmountByAssetId = tcAssetInfoValue.get(TcInputMySqlSalveService.TOTAL_SUFFIX).entrySet().stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, entry -> Integer.parseInt(entry.getValue()), (v1, v2) -> v2));
        }

        // 遍历当前所有的轻资产资方，比较配置头寸和实时放款额
        Map<String, Integer> finalTodayLendTotalAmountByAssetId = todayLendTotalAmountByAssetId;
        fundsPartners.stream().forEach(fundsPartner ->
        {
            // 当前放款额
            Integer todayLentAmount = Optional.ofNullable(finalTodayLendTotalAmountByAssetId.get(fundsPartner.getAssetId())).orElse(0);
            String tcAmount = Optional.ofNullable(tcLightAssetMap.get(fundsPartner.getAssetId())).orElse("0");

            Integer status = TC_NOT_ENOUGH;
            if (new BigDecimal(tcAmount).multiply(new BigDecimal(1_00_00)).compareTo(new BigDecimal(todayLentAmount)) > 0) {
                status = TC_ENOUGH;
            }
            fundTcStatus.put(String.join("_", fundsPartner.getAssetId(), TC_STATUS_SUFFIX), status);
        });

        return fundTcStatus;
    }

    /**
     * 头寸状态判断
     *
     * @return
     */
    public Map<String, Object> bankTcStatus(List<FundsPartner> fundsPartners,
                                            LightLendRouteContext lightLendRouteContext, Map<String, Object> facts) {
        Map<String, Object> fundTcStatus = new HashMap<>(16);
        // 资金配置中心配置的头寸额
        Map<String, String> tcLightAssetMap = Optional.ofNullable(lcConfigs.getTcLightAssetMap()).orElseGet(HashMap::new);
        lightLendRouteContext.setOriginTcLightAssetMap(tcLightAssetMap);

        // 资方当前实时放款额
        Map<String, Map<String, String>> tcAssetInfoValue;
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.TC_GET_BY_CACHE_SWITCH, lightLendRouteContext.getLendRouteReq().getUid(), lcConfigs.getFunGraySwitch())) {
            tcAssetInfoValue = tcInputMySqlService.getTcAssetInfoValueByCache();
        } else {
            tcAssetInfoValue = tcInputMySqlService.getTcAssetInfoValue(true);
        }
        Map<String, Integer> todayLendTotalAmountByAssetId = new HashMap<>();
        if (tcAssetInfoValue != null && !tcAssetInfoValue.isEmpty()) {
            todayLendTotalAmountByAssetId = tcAssetInfoValue.get(TcInputMySqlSalveService.TOTAL_SUFFIX).entrySet().stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, entry -> Integer.parseInt(entry.getValue()), (v1, v2) -> v2));
        }
        lightLendRouteContext.setTodayLendTotalAmountByAssetId(todayLendTotalAmountByAssetId);


        // 遍历当前所有的轻资产资方，比较配置头寸和实时放款额
        Map<String, Integer> finalTodayLendTotalAmountByAssetId = todayLendTotalAmountByAssetId;
        Map<String, Integer> tcMap = Maps.newHashMap();
        fundsPartners.stream().forEach(fundsPartner -> {
            // 当前放款额
            Integer todayLentAmount = Optional.ofNullable(finalTodayLendTotalAmountByAssetId.get(fundsPartner.getAssetId())).orElse(0);
            String tcAmount = Optional.ofNullable(tcLightAssetMap.get(fundsPartner.getAssetId())).orElse("0");
            Integer status = TC_NOT_ENOUGH;
            BigDecimal todayLentAmountDecimal = new BigDecimal(todayLentAmount);
            if (new BigDecimal(tcAmount).multiply(new BigDecimal(1_00_00)).compareTo(new BigDecimal(todayLentAmount)) > 0) {
                status = TC_ENOUGH;
            }
            fundTcStatus.put(String.join("_", fundsPartner.getAssetId(), TC_STATUS_SUFFIX), status);
            tcMap.put(fundsPartner.getAssetId(), status);
            fundTcStatus.put(String.join("_", fundsPartner.getAssetId(), TC_JINE_SUFFIX), new BigDecimal(tcAmount));
            fundTcStatus.put(String.join("_", fundsPartner.getAssetId(), TC_ZONGJI_SUFFIX), todayLentAmount <= 0 ? 0 : todayLentAmountDecimal.divide(new BigDecimal(1_00_00)));
        });
        facts.put(TC_ALL_BANK_STATUS, tcMap);
        return fundTcStatus;
    }

    /**
     * 获取可用额度信息
     *
     * @param context       策略执行上下文信息
     * @param fundsPartners 资方
     * @return 可用额度信息
     */
    public Map<String, Integer> getAvailableLimit(LightLendRouteContext context, List<FundsPartner> fundsPartners) {

        // REQ-30412 开关内从排序策略输出中获取对应的额度信息，灰度外走接口获取，后续接口获取的逻辑下线
        if (switchConfigService.lendMatchLimitSwitch(SwitchConfigService.STAGE_BOUND_FILTER, context.getLendRouteReq().getUid())) {
            return getAvailableLimitFromHengineOutput(context);
        } else {
            return getAvailableLimitFromAPIOld(context, fundsPartners);
        }
    }

    /**
     * 从排序策略输出中获取可用额度信息 这里获取到的资方都是可借资方
     *
     * @param context 策略执行上下文信息
     * @return 可用额度信息
     */
    private Map<String, Integer> getAvailableLimitFromHengineOutput(LightLendRouteContext context) {
        Map<String, Integer> availableLimitMap = Maps.newHashMap();
        LightLendRouteContext.LightFundInfo lightFundInfo = context.getLightFundInfo();

        // 经过排序策略后的资方列表
        List<LightSortSparklingResult.BanksInfo> bankList = lightFundInfo.getBankList();
        if (CollectionUtils.isEmpty(bankList)) {
            return availableLimitMap;
        }
        // 组装可用额度信息
        return bankList.stream().collect(Collectors.toMap(LightSortSparklingResult.BanksInfo::getBsyType, LightSortSparklingResult.BanksInfo::getCreditavailablelimit));

    }

    /**
     * 轻资产获取可用额度。老逻辑，调用接口获取
     *
     * @param fundsPartners 资方
     * @return 资方对应的可用额度信息map
     */
    private Map<String, Integer> getAvailableLimitFromAPIOld(LightLendRouteContext context, List<FundsPartner> fundsPartners) {
        String uid = context.getLendRouteReq().getUid();
        Map<String, Function<AvailableLimitInput, ?>> functions = Maps.newHashMap();
        Map<String, Integer> availableLimitMap = Maps.newHashMap();

        fundsPartners.stream()
//                .filter(fundsPartner -> !ASSETID_MAGICKEY_MAPPING.containsKey(fundsPartner.getAssetId()))
                .map(fundsPartner ->
                        AvailableLimitInput.builder()
                                .uid(uid)
                                .assetBank(fundsPartner.getBankCode())
                                .assetProductId(fundsPartner.getAssetId()).build()
                )
                .forEach(m -> functions.put(m.getAssetProductId(), c -> {
                    if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.LIGHT_LIMIT_QUERY_BY_ACCOUNT, uid, configs.getFunGraySwitchNew())) {
                        return availableLimitService.getAvailableLimitLightByAccount(m).getAssetAvailableLimit();
                    }
                    return availableLimitService.getAvailableLimitLight(m).getAssetAvailableLimit();
                }));

        Map<String, Object> resultMap = lendConcurrentService.executeTask(null, functions, threadPoolTaskExecutor);
        Optional.ofNullable(resultMap).ifPresent(result -> {
            result.forEach((key, value) -> availableLimitMap.put(key, Integer.parseInt(value.toString())));
        });

        return availableLimitMap;
    }


    /**
     * 资方支持的期数构建
     *
     * @param fundsPartners
     * @param lightLendRouteContext
     */
    public void bankSupportStageBuildLendRoute(List<FundsPartner> fundsPartners, LightLendRouteContext lightLendRouteContext) {
        String uid = lightLendRouteContext.getLendRouteReq().getUid();

        if (switchConfigService.lendMatchLimitSwitch(SwitchConfigService.STAGE_UPPER_LOWER_LIMIT, uid)) {
            // 分期上下限改走策略
            buildStageAmtMappingFromHengine(fundsPartners, lightLendRouteContext, uid);
            log.info("分期上下限制走策略获取结果：{}", JSON.toJSONString(lightLendRouteContext.getLendRuleAndBgwPeriodList()));
        } else {
            // 分期上下限走查资金接口
            log.info("轻资产资方分期构建节点:分期上下限制走接口获取结果开始：{}", JSON.toJSONString(lightLendRouteContext.getLendRuleAndBgwPeriodList()));
            buildStageAmtMappingFromBgw(fundsPartners, lightLendRouteContext, uid);
            log.info("轻资产资方分期构建节点:分期上下限制走接口获取结果结束：{}", JSON.toJSONString(lightLendRouteContext.getLendRuleAndBgwPeriodList()));
        }
    }

    /**
     * 从策略获取资金包分期上下限信息
     *
     * @param fundsPartners 准入口露出资方
     * @param context       轻资产路由上下文
     * @param uid           用户id
     */
    private void buildStageAmtMappingFromHengine(List<FundsPartner> fundsPartners, LightLendRouteContext context, String uid) {

        // 获取策略露出的资方上下限信息
        List<AssetSupportStageBo> supportStagesList = context.getLightFundInfo().getSupportStages();

        // 策略结果校验,校验通过则将List的分期上下限转为by assetId分组的分期上下限（策略不支持直接输出map）
        Map<String, List<AssetSupportStageBo>> supportStagesMap = Maps.newHashMap();
        boolean isValid = checkAndConvert(fundsPartners, supportStagesList, context.getLendRouteReq().getBizSerial(), uid, supportStagesMap);

        // 根据校验结果判断策略露出结果是否可用，如果不可用，需取兜底，并打印相关监控日志
        if (isValid) {
            handleStageAmtMapping(fundsPartners, context, uid, supportStagesMap);
        } else {
            // 兜底调用资金，获取分期上下限
            buildStageAmtMappingFromBgw(fundsPartners, context, uid);

            // 打印监控日志
            logMonitorService.stageAmtMappingErr(uid, context.getLendRouteReq().getBizSerial(), LogMonitorService.STAGE_AMT_MAPPING_EMPTY);
        }
    }

    /**
     * 处理资方分期上下限信息
     *
     * @param fundsPartners 准入露出资方
     * @param context       轻资产借款路由上下文
     * @param uid           用户id
     * @param supportStages 策略吐出支持分期信息
     */
    private void handleStageAmtMapping(List<FundsPartner> fundsPartners, LightLendRouteContext context, String uid, Map<String, List<AssetSupportStageBo>> supportStages) {

        Map<String, Map<Integer, PeriodAmountMapping>> lendRuleAndBgwPeriodList = Optional.ofNullable(context.getLendRuleAndBgwPeriodList()).orElseGet(HashMap::new);
        Map<String, Integer> defaultStageMap = Optional.ofNullable(context.getDefaultStage()).orElseGet(HashMap::new);
        fundsPartners.forEach(fundsPartner -> {
            String assetId = fundsPartner.getAssetId();
            try {
                List<AssetSupportStageBo> supportStageBos = supportStages.get(assetId);
                if (CollectionUtils.isNotEmpty(supportStageBos)) {
                    // 构建分期
                    Map<Integer, PeriodAmountMapping> periodAmountMappingMap = buildSupportStageAmtMapping(supportStageBos, assetId, context.getLendRouteReq().getBizSerial(), uid);
                    if (MapUtils.isNotEmpty(periodAmountMappingMap)) {
                        lendRuleAndBgwPeriodList.put(assetId, periodAmountMappingMap);
                    }
                    // 默认分期
                    Integer defaultStage = getDefaultStageFromHengine(supportStageBos);
                    if (Objects.nonNull(defaultStage)) {
                        defaultStageMap.put(assetId, defaultStage);
                    }
                }
            } catch (Exception e) {
                LELog.warn(log, e, () -> LogPayLoad.of(String.format("资方分期构建失败，资方:%s", assetId), context.getLendRouteReq().getBizSerial()));
            }
        });
        context.setLendRuleAndBgwPeriodList(lendRuleAndBgwPeriodList);
        context.setDefaultStage(defaultStageMap);
        context.setPeriodAmountMappingFromHengine(true);
    }

    /**
     * 策略结果吐出的默认期数
     *
     * @param supportStageBos 策略吐出的支持的分期信息
     * @return 默认期数
     */
    private Integer getDefaultStageFromHengine(List<AssetSupportStageBo> supportStageBos) {
        if (CollectionUtils.isEmpty(supportStageBos)) {
            return null;
        }
        Optional<AssetSupportStageBo> stagesResp = supportStageBos.stream()
                .filter(AssetSupportStageBo::getIsDefault)
                .findFirst();
        return stagesResp.map(AssetSupportStageBo::getKey).orElse(null);
    }

    /**
     * 构建对应资方的分期上下限金额信息
     *
     * @param supportStageBos 支持的分期信息
     * @param assetId         资金包
     * @return 资方的分期上下限金额信息
     */
    private Map<Integer, PeriodAmountMapping> buildSupportStageAmtMapping(List<AssetSupportStageBo> supportStageBos, String assetId, String bizSerial, String uid) {
        return supportStageBos.stream()
                .filter(fundStage -> {
                    try {
                        boolean correctData = Objects.nonNull(fundStage.getKey())
                                && Objects.nonNull(fundStage.getMinAmt())
                                && Objects.nonNull(fundStage.getMaxAmt())
                                && fundStage.getMinAmt() <= fundStage.getMaxAmt();
                        if (BooleanUtils.isFalse(correctData)) {
                            // 数据异常打印日志
                            logMonitorService.stageAmtMappingErr(uid, bizSerial, LogMonitorService.STAGE_AMT_MAPPING_DATA_ERR);
                        }
                        return correctData;
                    } catch (Exception e) {
                        LELog.warn(log, e, () -> String.format("分期过滤异常，流水号:%s,分期:%s,资方:%s", bizSerial, fundStage.getKey(), assetId));
                        return false;
                    }
                })
                .map(fundStage ->
                        PeriodAmountMapping.builder()
                                .period(fundStage.getKey())
                                .minAmt(new BigDecimal(fundStage.getMinAmt()))
                                .maxAmt(new BigDecimal(fundStage.getMaxAmt()))
                                .build()
                ).collect(Collectors.toMap(PeriodAmountMapping::getPeriod, Function.identity(), (x1, x2) -> x2));
    }

    /**
     * 校验策略吐出的资方上下限是否可用
     *
     * @param fundsPartners 准入露出的资金包
     * @param supportStages 策略吐出的资方上下限
     * @param bizSerial     当前借款路由执行流水号
     * @param uid           用户id
     * @return 是否可用
     */
    private boolean checkAndConvert(List<FundsPartner> fundsPartners, List<AssetSupportStageBo> supportStages, String bizSerial, String uid, Map<String, List<AssetSupportStageBo>> supportStagesMap) {

        // 策略吐出资方上下限为空，不可用
        if (CollectionUtils.isEmpty(supportStages)) {
            return false;
        }
        try {
            // by 资金包分组
            supportStagesMap.putAll(supportStages.stream().collect(Collectors.groupingBy(AssetSupportStageBo::getAssetId)));
            if (MapUtils.isEmpty(supportStagesMap)) {
                return false;
            }

            // 获取准入露出的资金包
            List<String> assetIds = fundsPartners.stream().map(FundsPartner::getAssetId).collect(Collectors.toList());

            // 判断分期上下限中的资方是否在准入露出的资金包中没有，如果需要需要打印日志，但是上下限结果是可用的
            List<String> assetIdsNotInSupportStages = assetIds.stream().filter(assetId -> !supportStagesMap.containsKey(assetId)).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(assetIdsNotInSupportStages)) {
                // 打印监控日志
                logMonitorService.stageAmtMappingErr(uid, bizSerial, LogMonitorService.STAGE_AMT_MAPPING_LACK);
            }
            return true;
        } catch (Exception e) {
            log.error("获取资方支持分期上下限失败,{}", bizSerial, e);
            return false;
        }
    }


    /**
     * 调用资方获取资方支持分期上下限
     *
     * @param fundsPartners         准入口露出资方
     * @param lightLendRouteContext 轻资产路由上下文
     * @param uid                   用户id
     */
    private void buildStageAmtMappingFromBgw(List<FundsPartner> fundsPartners, LightLendRouteContext
            lightLendRouteContext, String uid) {
        // 根据 assertId 和bankCode获取资方支持分期
        fundsPartners.forEach(fundsPartner -> {
            String assetId = fundsPartner.getAssetId();
            try {
                List<GetAvailableStagesResp> bgAvailableStages = bankGatewayProxyService.getAvailableStages(GetAvailableStagesReq.builder()
                        .uid(uid)
                        .bank(fundsPartner.getBankCode())
                        .assetId(assetId)
                        .build());
                // 构建分期
                Map<Integer, PeriodAmountMapping> periodAmountMappingMap = buildPeriodAmountMapping(bgAvailableStages, assetId);

                // 资方分期列表
                Map<String, Map<Integer, PeriodAmountMapping>> lendRuleAndBgwPeriodList = Optional.ofNullable(lightLendRouteContext.getLendRuleAndBgwPeriodList()).orElseGet(HashMap::new);
                lendRuleAndBgwPeriodList.put(assetId, periodAmountMappingMap);
                lightLendRouteContext.setLendRuleAndBgwPeriodList(lendRuleAndBgwPeriodList);

                // 分期列表对应默认分期
                Integer defaultStage = getDefaultStage(bgAvailableStages);
                if (Objects.nonNull(defaultStage)) {
                    Map<String, Integer> defaultStageMap = Optional.ofNullable(lightLendRouteContext.getDefaultStage()).orElseGet(HashMap::new);
                    defaultStageMap.put(assetId, defaultStage);
                    lightLendRouteContext.setDefaultStage(defaultStageMap);
                }
            } catch (Exception e) {
                LELog.warn(log, e, () -> LogPayLoad.of(String.format("资方分期构建失败，资方:%s", assetId),
                        lightLendRouteContext.getLendRouteReq().getBizSerial()));
            }
        });
    }

    /**
     * 根据资金返回的分期列表获取默认信息
     *
     * @param bgAvailableStages 资金返回的分期列表
     * @return 默认分期
     */
    private Integer getDefaultStage(List<GetAvailableStagesResp> bgAvailableStages) {
        if (CollectionUtils.isEmpty(bgAvailableStages)) {
            return null;
        }
        Optional<GetAvailableStagesResp> stagesResp = bgAvailableStages.stream()
                .filter(GetAvailableStagesResp::getIsDefault)
                .findFirst();
        return stagesResp.map(getAvailableStagesResp -> Integer.valueOf(getAvailableStagesResp.getKey())).orElse(null);
    }

    /**
     * 兼容原有逻辑：将资方获取分期接口返回的数据转换为资金配置中心的数据类型
     *
     * @param availableStagesResp 资方获取分期接口返回的数据
     * @param assertId            资金ID
     * @return 变更后的数据集合
     */
    public Map<Integer, PeriodAmountMapping> buildPeriodAmountMapping
    (List<GetAvailableStagesResp> availableStagesResp, String assertId) {
        return availableStagesResp.stream()
                .filter(fundStage -> {
                    try {
                        Integer.parseInt(fundStage.getKey());
                        return fundStage.getMin() <= fundStage.getMax();
                    } catch (Exception e) {
                        LELog.warn(log, e, () -> String.format("分期过滤异常，分期:%s,资方:%s", fundStage.getKey(), assertId));
                    }
                    return false;
                })
                .map(fundStage ->
                        PeriodAmountMapping.builder()
                                .period(Integer.parseInt(fundStage.getKey()))
                                .minAmt(new BigDecimal(fundStage.getMin()))
                                .maxAmt(new BigDecimal(fundStage.getMax()))
                                .build()
                ).collect(Collectors.toMap(PeriodAmountMapping::getPeriod, Function.identity(), (x1, x2) -> x2));
    }

    /**
     * 获取用户轻资产总额度
     *
     * @param uid
     * @return
     */
    public Integer getUserLightTotalAvailableLimit(String uid) {
        // 查询额度
        List<GetLimitResp> limitRespList = creditAccountFeignClient.listLimitsV1(GetLimitReq.builder()
                .uid(uid)
                .businessTypes(Lists.newArrayList(BusinessTypeEnum.TT_CASH.name()))
                .requireMarketLimit(false)
                .requireAvailableLightAssetAccounts(false)
                .build());
        if (limitRespList == null || limitRespList.isEmpty()) {
            return -1;
        }
        return limitRespList.get(0).getRiskAvailableAcl();
    }

    public Map<String, Boolean> getAssetIDFuseMap(List<FundsPartner> fundsPartners) {
        if (fundsPartners == null || fundsPartners.isEmpty()) {
            return Maps.newHashMap();
        }

        try {
            Map<String, Boolean> map = inputKeysService.getFusingKeysByAllAssetId(true);
            if (MapUtils.isNotEmpty(map)) {
                Map<String, Boolean> resultMap = new HashMap<>(128);
                for (FundsPartner fund : fundsPartners) {

                    String key = StringUtils.join(fund.getBankCode(), "-", fund.getAssetId());
                    if (map.containsKey(key)) {
                        resultMap.put(StringUtils.join(fund.getAssetId(), LendRouteInputKeyV3Service.InputKey.FUSE_SUFFIX), map.get(key));
                    }
                }
                return resultMap;
            }
            return Maps.newHashMap();
        } catch (Exception e) {
            log.warn(ErrorRspCode.GET_FUND_FUSE_ERROR.getMsg(), e);
            return Maps.newHashMap();
        }
    }

}
