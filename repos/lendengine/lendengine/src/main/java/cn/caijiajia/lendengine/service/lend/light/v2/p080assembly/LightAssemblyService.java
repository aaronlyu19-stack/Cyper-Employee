package cn.caijiajia.lendengine.service.lend.light.v2.p080assembly;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.lendengine.common.bo.BankInfoBo;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.BankStatusEnum;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.RepayPlanWay;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LeBizActionCode;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.LightReRouteSupportService;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.SwitchConfigService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lend.bo.LightSortSparklingResult;
import cn.caijiajia.lendengine.service.lend.light.LightLendFunctionService;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.LightRouteConstants;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.tracking.TrackingService;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.service.lend.light.LightRouteConstants.*;

/**
 * 轻资产路由结果构建节点
 *
 * @author 付晓飞
 * @date 2022/10/10 10:09 上午
 */
@Slf4j
@Service(BizFlowConstants.L_ASSEMBLY_V2)
public class LightAssemblyService extends AbstractBizFlowLendService {

    @Autowired
    private ILendApplyService lendApplyService;

    @Autowired
    private LcConfigs configs;

    @Autowired
    private LightLendFunctionService lightLendFunctionService;

    @Autowired
    private LightReRouteSupportService lightReRouteSupportService;

    @Autowired
    private TrackingService trackingService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private FundConfigService fundConfigService;


    @Override
    public String getBizNodeName() {
        return "轻资产路由结果构建节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context) {
        LendRouteV3Resp lightLendRouteResp = Optional.ofNullable(context.getLendRouteResp()).orElseGet(LendRouteV3Resp::new);
        context.setLendRouteResp(lightLendRouteResp);
        // 1. 获取排序策略结果
        LightSortSparklingResult sparklingResult = context.getLightFundInfo().getLightSortSparklingContext().getLightSortSparklingResult();

        // 2. 构建路由结果 ： LendRouteV3Resp
        lightLendRouteResp.setLoanAllow(sparklingResult.getLoanAllow());
        lightLendRouteResp.setAppLayout(sparklingResult.getAppLayout());
        lightLendRouteResp.setResultNo(context.getLightFundInfo().getRejectNoList());
        lightLendRouteResp.setLightPreLoan(context.getLightFundInfo().getLightSortSparklingContext().isLightPreLoan());
        // 如果策略没有返回资方信息，抛异常
        if (LOAN_ALLOW_TYPE_0.equals(sparklingResult.getLoanAllow())) {
            lightLendRouteResp.setLoanMsg(DEFAULT_LOAN_MSG);
            logWarn(LightFundRouteStepEnum.DATA_ASSEMBLY, "轻资产路由策略返回不可借款", context, false);
            return createSuccessProcessResult();
        }

        // 重转轻和轮询场景构建
        if (lightReRouteSupportService.h2LAndPollingScene(processContext)) {
            return buildH2LAndPollingResult(context, sparklingResult, lightLendRouteResp);
        }

        // 3. 筛选bank
        bankBuild(context, lightLendRouteResp, sparklingResult);
        List<BankInfoBo> bankInfos = lightLendRouteResp.getBanksInfo();

        // 4. 分期构建
        // 预借款注入可用分期列表
        if (context.getLendRouteResp().isLightPreLoan()) {
            injectAvailableStageListForPreLoan(context);
        }
        for (BankInfoBo bankInfoBo : bankInfos) {
            if (bankInfoBo.isEnable()) {
                assignStageInfo(processContext, context, bankInfoBo);
            }
        }

        // 5. 结果构建
        resultAssembly(context, lightLendRouteResp, bankInfos);
        // 轻资产预借款构建
        if (lightLendRouteResp.isLightPreLoan() && "1".equals(lightLendRouteResp.getLoanAllow())) {
            assembleForLightPreLoan(context);
        }
        context.setLendRouteResp(lightLendRouteResp);
        return createSuccessProcessResult();
    }

    /**
     * bank构建
     *
     * @param context
     * @param lightLendRouteResp
     * @param sparklingResult
     */
    private void bankBuild(LightLendRouteContext context, LendRouteV3Resp lightLendRouteResp, LightSortSparklingResult sparklingResult) {
        List<BankInfoBo> bankInfos = sparklingResult.getBankList().stream()
                .filter(bank -> assemblyFilter(context, bank))
                .map(strategyInfo -> {
                    BankInfoBo bankInfo = covertBankInfoBo(context, strategyInfo);
                    bankInfo.setAvailableLimit(getAvailableLimit(context, strategyInfo));
                    return bankInfo;
                }).collect(Collectors.toList());
        // 预借款需要排除不可用资方
        if (context.getLendRouteResp().isLightPreLoan()) {
            bankInfos = bankInfos.stream().filter(bankInfoBo ->
            {
                boolean enable = bankInfoBo.isEnable();
                if (!enable) {
                    context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.DATA_ASSEMBLY, bankInfoBo.getRefuseReason(), bankInfoBo.getAssetId());
                }
                return enable;
            }).collect(Collectors.toList());
        }
        lightLendRouteResp.setBanksInfo(bankInfos);
    }

    /**
     * 数据转换
     *
     * @param lightLendRouteContext
     * @param strategyInfo
     * @return
     */
    private BankInfoBo covertBankInfoBo(LightLendRouteContext lightLendRouteContext, LightSortSparklingResult.BanksInfo strategyInfo) {
        FundsPartner fundsPartner = lightLendRouteContext.getOriginAvailableAssetIdAndBankMapping()
                .get(strategyInfo.getBsyType());
        BankInfoBo bankInfo = BankInfoBo.builder()
                .assetId(strategyInfo.getBsyType())
                .bank(fundsPartner.getBankCode())
                .bankName(fundsPartner.getBankName())
                .assetName(fundsPartner.getAssetName())
                .repayType(strategyInfo.getRepayType())
                .cornerMark(strategyInfo.getCornerMark())
                .accountType(strategyInfo.getAccountType())
                .annualFeeRate(strategyInfo.getRate())
                .repayPlanWay(strategyInfo.getRepayPlanWay() != null ? (strategyInfo.getRepayPlanWay() == 1 ? RepayPlanWay.SELF.name() : RepayPlanWay.BANK.name()) : null)
                .enable(!LOAN_ALLOW_TYPE_0.equals(strategyInfo.getLoanAllow()))
                .build();

        if (bankInfo.isEnable()) {
            // 查询是否有审核中订单
            Date endTime = new Date();
            Date startDate = DateUtils.addDays(endTime, -7);
            List<TLendApply> tLendApplies = lendApplyService.queryLendApply(lightLendRouteContext.getLendRouteReq().getUid(), LendApplyStatus.auditing.name(), strategyInfo.getBsyType(), startDate, endTime);
            if (!CollectionUtils.isEmpty(tLendApplies)) {
                bankInfo.setStatus(BankStatusEnum.AUDITING.name());
                bankInfo.setEnable(false);
            }
        } else {
            bankInfo.setRefuseReason(DEFAULT_LOAN_MSG);
            bankInfo.setStatus(BankStatusEnum.REFUSE.name());
        }
        return bankInfo;
    }

    /**
     * 预借款分期构建(放在此处是因为需要先过滤掉不可用资方)
     *
     * @param lightLendRouteContext
     */
    private void injectAvailableStageListForPreLoan(LightLendRouteContext lightLendRouteContext) {
        List<BankInfoBo> bankInfoBos = lightLendRouteContext.getLendRouteResp().getBanksInfo();
        if (bankInfoBos == null || bankInfoBos.isEmpty()) {
            return;
        }
        bankInfoBos.forEach(bankInfoBo -> {
            // 构建所有资方的分期进到上下文，防止有些资方没有可用分期
            Map<Integer, PeriodAmountMapping> periodAmountMappingMap = lightLendRouteContext.getLendRuleAndBgwPeriodList().get(bankInfoBo.getAssetId());
            if (periodAmountMappingMap == null || periodAmountMappingMap.isEmpty()) {
                return;
            }
            List<PeriodAmountMapping> periodAmountMappings = new ArrayList<>();
            periodAmountMappings.addAll(periodAmountMappingMap.values());
            if (MapUtils.isEmpty(lightLendRouteContext.getMixAfterAssetIdPeriodMapping())) {
                lightLendRouteContext.setMixAfterAssetIdPeriodMapping(new HashMap<>());
            }
            lightLendRouteContext.getMixAfterAssetIdPeriodMapping().put(bankInfoBo.getAssetId(), periodAmountMappings);
        });
    }

    /**
     * 结果构建
     *
     * @param context
     * @param lightLendRouteResp
     * @param bankInfos
     */
    private void resultAssembly(LightLendRouteContext context, LendRouteV3Resp lightLendRouteResp, List<BankInfoBo> bankInfos) {
        // 可用状态必须有分期信息,否则设置为不可用
        bankInfos = Optional.of(bankInfos.stream().filter(Objects::nonNull).peek(bankInfoBo -> {
            if (bankInfoBo.isEnable() && CollectionUtils.isEmpty(bankInfoBo.getStageBos())) {
                bankInfoBo.setEnable(Boolean.FALSE);
                bankInfoBo.setStatus(BankStatusEnum.REFUSE.name());
                bankInfoBo.setRefuseReason(LightRouteConstants.ENABLE_STAGE_EMPTY_REASON);
            }
        }).collect(Collectors.toList())).orElseGet(ArrayList::new);

        // 组装结果基础信息
        resultAssembleBase(context, lightLendRouteResp, bankInfos);
    }

    /**
     * 预借款结果数据构建
     *
     * @param lightLendRouteContext
     */
    private void assembleForLightPreLoan(LightLendRouteContext lightLendRouteContext) {
        //数据校验
        LendRouteV3Resp lightLendRouteResp = lightLendRouteContext.getLendRouteResp();
        Integer userLightTotalAvailableLimit = lightLendFunctionService.getUserLightTotalAvailableLimit(lightLendRouteContext.getLendRouteReq().getUid());
        if (!isValidPreLoan(lightLendRouteContext, userLightTotalAvailableLimit)) {
            lightLendRouteResp.setLoanAllow(LOAN_ALLOW_TYPE_0);
            lightLendRouteResp.setLoanMsg(DEFAULT_LOAN_MSG);
            lightLendRouteResp.setBanksInfo(null); //清空不必要的信息
            lightLendRouteResp.setAssetBank(null);
            lightLendRouteResp.setAssetProductId(null);
            return;
        }
        lightLendRouteResp.getBanksInfo().stream().findFirst().ifPresent(bankInfoBo -> {
            lightLendRouteResp.setAssetBank(bankInfoBo.getBank());
            lightLendRouteResp.setAssetProductId(bankInfoBo.getAssetId());
        });

        BankInfoBo bankInfoBo = lightLendRouteResp.getBanksInfo().get(0);
        if (userLightTotalAvailableLimit > bankInfoBo.getAvailableLimit()) {
            //构造一个不可用的卡片,用户剩余额度占位
            BankInfoBo refuseBankInfo = BankInfoBo.builder()
                    .assetId(null)
                    .bank(null)
                    .bankName(null)
                    .assetName(null)
                    .availableLimit(userLightTotalAvailableLimit - bankInfoBo.getAvailableLimit())
                    .repayType(bankInfoBo.getRepayType())
                    .cornerMark(bankInfoBo.getCornerMark())
                    .accountType(bankInfoBo.getAccountType())
                    .annualFeeRate(null)
                    .enable(false)
                    .status(BankStatusEnum.REFUSE.name())
                    .refuseReason(DEFAULT_LOAN_MSG)
                    .build();
            lightLendRouteResp.getBanksInfo().add(refuseBankInfo);
        }

    }

    /**
     * 预借款验证
     *
     * @param context
     * @param userLightTotalAvailableLimit
     * @return
     */
    private boolean isValidPreLoan(LightLendRouteContext context, Integer userLightTotalAvailableLimit) {

        if (BooleanUtils.isTrue(context.getLendRouteReq().getRejectLightPreLoan())) {
            context.setPreLoanRefuseReason(LightRouteConstants.PARAM_NOT_SUPPORT_LIGHT_PRELOAN_REASON);
            return false;
        }

        if (!BizTypeCode.isCash(context.getLendRouteReq().getBizType())) {
            context.setPreLoanRefuseReason(LightRouteConstants.BIZ_TYPE_NOT_SUPPORT_LIGHT_PRELOAN_REASON);
            return false; //仅TT_CASH支持预借款
        }

        LendRouteV3Resp lightLendRouteResp = context.getLendRouteResp();
        List<BankInfoBo> bankInfoBos = lightLendRouteResp.getBanksInfo();
        if (bankInfoBos == null || bankInfoBos.isEmpty()) {
            context.setPreLoanRefuseReason(LightRouteConstants.ENABLE_BANK_EMPTY_REASON);
            return false;
        }

        bankInfoBos = lightLendRouteResp.getBanksInfo().stream().filter(
                // 判断资方是否可用
                bankInfoBo -> bankAvailableJudge(context, userLightTotalAvailableLimit, bankInfoBo)
        ).collect(Collectors.toList());
        if (bankInfoBos.isEmpty()) {
            context.setPreLoanRefuseReason(LightRouteConstants.ENABLE_BANK_EMPTY_REASON);
            return false;
        }
        if (bankInfoBos.size() > 1) {
            for (int i = 1; i < bankInfoBos.size(); i++) {
                context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.DATA_ASSEMBLY, "预借款只取路出的第一家资方", bankInfoBos.get(i).getAssetId());
            }
            bankInfoBos = bankInfoBos.subList(0, 1);
        }
        lightLendRouteResp.setBanksInfo(bankInfoBos);
        return true;
    }

    /**
     * 判断预借款资方是否可用
     *
     * @param context                      轻资产借款流程上下文
     * @param userLightTotalAvailableLimit 用户可用总额度
     * @param bankInfoBo                   当前判断的资方
     * @return
     */
    private boolean bankAvailableJudge(LightLendRouteContext context, Integer userLightTotalAvailableLimit, BankInfoBo bankInfoBo) {
        // 是否可用
        if (!bankInfoBo.isEnable()) {
            context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.DATA_ASSEMBLY,
                    bankInfoBo.getRefuseReason(), bankInfoBo.getAssetId());
            return false;
        }

        // 还款方式校验
        if (StringUtils.isBlank(bankInfoBo.getRepayPlanWay())) {
            context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.DATA_ASSEMBLY, "参数缺失:repayPlanWay", bankInfoBo.getAssetId());
            return false;
        }

        // 费率校验
        if (RepayPlanWay.isSelf(bankInfoBo.getRepayPlanWay())) {
            if (bankInfoBo.getAnnualFeeRate() == null
                    || BigDecimal.valueOf(0.0899).compareTo(bankInfoBo.getAnnualFeeRate()) > 0
                    || BigDecimal.valueOf(0.3599).compareTo(bankInfoBo.getAnnualFeeRate()) < 0) {
                context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.DATA_ASSEMBLY, String.format("费率参数缺失或者不在【0.0899,0.3599】范围内,当前值为:%s", bankInfoBo.getAnnualFeeRate()), bankInfoBo.getAssetId());
                return false;
            }
        }
        // 额度范围校验
        Map<String, Integer> loanLimitMap = configs.getLoanLimitMap();
        Integer preLoanMaxLimit = loanLimitMap.get(LendengineConstants.LIGHT_PRE_LOAN_MAX_LIMIT);
        Integer preLoanMinLimit = loanLimitMap.get(LendengineConstants.LIGHT_PRE_LOAN_MIN_LIMIT);
        if (bankInfoBo.getAvailableLimit() > preLoanMaxLimit && !context.getLendRouteReq().isHasLightAccount()) {
            bankInfoBo.setAvailableLimit(preLoanMaxLimit);
        }
        int maxLimit;
        if (switchConfigService.lendMatchLimitSwitch(SwitchConfigService.LIMIT_LESS_500, context.getLendRouteReq().getUid())) {
            maxLimit = preLoanMaxLimit;
        } else {
            maxLimit = userLightTotalAvailableLimit == -1 ? preLoanMaxLimit : userLightTotalAvailableLimit;
        }
        if (bankInfoBo.getAvailableLimit() < preLoanMinLimit || bankInfoBo.getAvailableLimit() > maxLimit) {
            context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.DATA_ASSEMBLY,
                    String.format("用户可用额度不在【%s,%s】范围内,当前值为:%s", preLoanMinLimit, maxLimit, bankInfoBo.getAvailableLimit()), bankInfoBo.getAssetId());
            return false;
        }

        return true;
    }

    /**
     * 分期构建
     *
     * @param context  上下文
     * @param bankInfo 资方信息
     */
    private void assignStageInfo(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context, BankInfoBo bankInfo) {
        // 设置资方分期信息，期数及每个分期的金额返回，默认分期
        Map<String, List<PeriodAmountMapping>> mixAfterAssetIdPeriodMapping = context.getMixAfterAssetIdPeriodMapping();
        if (!ObjectUtils.isEmpty(mixAfterAssetIdPeriodMapping)
                && !ObjectUtils.isEmpty(mixAfterAssetIdPeriodMapping.get(bankInfo.getAssetId()))) {

            // 获取默认分期
            Integer defaultStage = getDefaultStage(context, bankInfo, mixAfterAssetIdPeriodMapping);

            String assetId = bankInfo.getAssetId();
            List<PeriodAmountMapping> mappings = mixAfterAssetIdPeriodMapping.get(assetId);
            LightSortSparklingResult lightSortSparklingResult = context.getLightFundInfo().getLightSortSparklingContext().getLightSortSparklingResult();
            List<StageBoV3> stageBos = mappings.stream().map(periodAmountMapping ->
                    StageBoV3.builder()
                            .stage(periodAmountMapping.getPeriod())
                            .min(periodAmountMapping.getMinAmt().intValue())
                            .max(getMaxUpperLimit(processContext, context, bankInfo, lightSortSparklingResult, periodAmountMapping))
                            .defaultStage(periodAmountMapping.getPeriod().equals(defaultStage))
                            .enable(true)
                            .build()
            ).collect(Collectors.toList());

            bankInfo.setMinLoanAmount(stageBos.stream().filter(StageBoV3::isDefaultStage).map(StageBoV3::getMin).findFirst().get());
            bankInfo.setStageBos(stageBos);
        }
    }

    /**
     * 获取默认分期信息
     *
     * @param context                      流程上下文
     * @param bankInfo                     银行信息
     * @param mixAfterAssetIdPeriodMapping 资方对应期数及金额
     * @return 默认分期
     */
    private Integer getDefaultStage(LightLendRouteContext context, BankInfoBo bankInfo, Map<String, List<PeriodAmountMapping>> mixAfterAssetIdPeriodMapping) {

        List<Integer> stageList = mixAfterAssetIdPeriodMapping.get(bankInfo.getAssetId())
                .stream().map(PeriodAmountMapping::getPeriod).collect(Collectors.toList());
        Integer maxStage = stageList.stream().mapToInt(Integer::intValue).max().getAsInt();
        try {
            Integer defaultStage;
            Map<String, Integer> defaultStageMap = context.getDefaultStage();
            // 默认分期列表为空，返回最大分期作为默认分期
            if (MapUtils.isEmpty(defaultStageMap)) {
                return maxStage;
            }
            defaultStage = defaultStageMap.get(bankInfo.getAssetId());
            // 默认分期列表中不存在该资方的分期||期数列表中不存在该默认分期，返回最大分期作为默认分期
            if (Objects.isNull(defaultStage) || !stageList.contains(defaultStage)) {
                return maxStage;
            }
            return defaultStage;
        } catch (Exception e) {
            LELog.error(log, e, () -> LogPayLoad.of("获取默认分期信息异常", bankInfo));
            return maxStage;
        }
    }

    /**
     * 获取分期上限金额
     *
     * @param context                  路由流程上下文
     * @param bankInfo                 当前借款资方银行信息
     * @param lightSortSparklingResult 排序策略输出结果
     * @param periodAmountMapping      当前分期信息
     * @return 分期上限金额
     */
    private int getMaxUpperLimit(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context, BankInfoBo bankInfo, LightSortSparklingResult lightSortSparklingResult, PeriodAmountMapping periodAmountMapping) {
        int maxUpperLimit = periodAmountMapping.getMaxAmt().intValue();
        if (BooleanUtils.isFalse(context.isPeriodAmountMappingFromHengine())) {
            // 如果分期上下限不是从策略来的，则需要与用户的可用额度取小，否则，直接以策略输出为准
            maxUpperLimit = Math.min(periodAmountMapping.getMaxAmt().intValue(), getAvailableLimit(context, lightSortSparklingResult.getBankList().stream().filter(x -> StringUtils.equals(x.getBsyType(), bankInfo.getAssetId())).findFirst().orElse(LightSortSparklingResult.BanksInfo.builder().bsyType(bankInfo.getBank()).build())));
        }

        // 打印分期上限结果
        trackingService.trackingSparklingRecord(processContext, periodAmountMapping, maxUpperLimit, LeBizActionCode.TRADE_LEND_FIRST_STAGE_FILTER_UP);
        return maxUpperLimit;
    }

    /**
     * 获取资方配置
     *
     * @param lightLendRouteContext 轻资产路由上下文
     * @param assetId               资金包id
     * @return 资方配置
     */
    private FundConfigLendConfig getLendConfig(LightLendRouteContext lightLendRouteContext, String assetId) {
        if (!lightLendRouteContext.getOriginAvailableAssetIdAndBankMapping().containsKey(assetId)) {
            return null;
        }
        String key = String.join("-",
                lightLendRouteContext.getOriginAvailableAssetIdAndBankMapping().get(assetId).getBankCode(),
                assetId);
        return fundConfigService.getLendConfig(key);
    }

    private Integer getAvailableLimit(LightLendRouteContext lightLendRouteContext, LightSortSparklingResult.BanksInfo bankInfo) {
        if (lightLendRouteContext.getLendRouteResp().isLightPreLoan()) {
            return TradeUtils.nvl(bankInfo.getCreditavailablelimit(), 0);
        }
        return Optional.ofNullable(lightLendRouteContext.getAssetIdAvailableLimitMapping()).map(m -> m.get(bankInfo.getBsyType())).orElse(0);
    }

    /**
     * 数据组装过滤
     *
     * @param context
     * @param bank
     * @return
     */
    private boolean assemblyFilter(LightLendRouteContext context, LightSortSparklingResult.BanksInfo bank) {
        if (getAvailableLimit(context, bank) <= 0) {
            context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.DATA_ASSEMBLY, "额度不足", bank.getBsyType());
            return false;
        }
        if (getLendConfig(context, bank.getBsyType()) == null) {
            logWarn(LightFundRouteStepEnum.DATA_ASSEMBLY, String.format("排序策略的资方：%s, 基础资金池/白名单列表中不存在", bank.getBsyType()), context, true);
            context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.DATA_ASSEMBLY, "基础资金池/白名单列表中不存在该资方", bank.getBsyType());
            return false;
        }
        return true;
    }

    /**
     * 组装结果基础信息
     * 该方法用于根据给定的上下文和贷款响应信息，组装最终的贷款结果信息。主要逻辑包括：
     * 1. 检查是否有可用的资方，如果没有则设置相应的标志和消息；
     * 2. 如果存在可用资方，则设置资产方和资产产品ID；
     * 3. 如果没有可用资方，则记录警告日志，并设置相应的标志和消息。
     *
     * @param context            路由上下文，包含请求的相关信息。
     * @param lightLendRouteResp 轻贷款路由响应对象，用于存储最终的贷款响应信息。
     * @param bankInfos          银行信息列表，包含各个银行的详细信息。
     */
    private void resultAssembleBase(LightLendRouteContext context, LendRouteV3Resp lightLendRouteResp, List<BankInfoBo> bankInfos) {
        //总标志不为0必须有可用资方，否则设置为0
        if (!LOAN_ALLOW_TYPE_0.equals(lightLendRouteResp.getLoanAllow()) && bankInfos.stream().noneMatch(BankInfoBo::isEnable)) {
            lightLendRouteResp.setLoanAllow(LOAN_ALLOW_TYPE_0);
            lightLendRouteResp.setLoanMsg(DEFAULT_LOAN_MSG);
            lightLendRouteResp.setLoanCode(LIGHT_ASSEMBLY_NO_ASSET_CODE);
        }
        if (!CollectionUtils.isEmpty(lightLendRouteResp.getBanksInfo())) {
            lightLendRouteResp.getBanksInfo().stream().filter(BankInfoBo::isEnable).findFirst().ifPresent(bankInfoBo -> {
                lightLendRouteResp.setAssetBank(bankInfoBo.getBank());
                lightLendRouteResp.setAssetProductId(bankInfoBo.getAssetId());
            });
        } else {
            logWarn(LightFundRouteStepEnum.DATA_ASSEMBLY, "轻资产路由撮合后无可用资方", context, false);
            // 如果没有可用资方，返回上游响应码200，话术取loanReason
            lightLendRouteResp.setLoanAllow(LOAN_ALLOW_TYPE_0);
            lightLendRouteResp.setLoanMsg(DEFAULT_LOAN_MSG);
            lightLendRouteResp.setLoanCode(LIGHT_ASSEMBLY_NO_ASSET_CODE);
        }
    }

    /**
     * 重转轻场景和轮询场景结果信息组装
     *
     * @param context            路由上下文，包含请求的上下文信息。
     * @param sparklingResult    包含资金方列表的.sparkling结果。
     * @param lightLendRouteResp 轻量级放贷路由响应对象，用于存储处理后的结果。
     * @return ProcessResult 处理结果，此处始终返回成功。
     */
    private ProcessResult buildH2LAndPollingResult(LightLendRouteContext context, LightSortSparklingResult sparklingResult, LendRouteV3Resp lightLendRouteResp) {
        // 构建资金包列表
        List<BankInfoBo> bankInfos = sparklingResult.getBankList().stream()
                .filter(x -> getLendConfig(context, x.getBsyType()) != null)
                .map(strategyInfo -> covertBankInfoBo(context, strategyInfo)).collect(Collectors.toList());
        lightLendRouteResp.setBanksInfo(bankInfos);
        //总标志不为0必须有可用资方，否则设置为0
        if (!LOAN_ALLOW_TYPE_0.equals(lightLendRouteResp.getLoanAllow()) && bankInfos.stream().noneMatch(BankInfoBo::isEnable)) {
            lightLendRouteResp.setLoanAllow(LOAN_ALLOW_TYPE_0);
            lightLendRouteResp.setLoanMsg(DEFAULT_LOAN_MSG);
        }
        // 组装结果基础信息
        resultAssembleBase(context, lightLendRouteResp, bankInfos);
        context.setLendRouteResp(lightLendRouteResp);
        return createSuccessProcessResult();
    }

}
