package cn.caijiajia.lendengine.service.lend.light;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bankgateway.common.dto.CreditInfoMsg;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundwall.common.bo.AvailableStageBo;
import cn.caijiajia.fundwall.common.bo.FeatureCreditInfoBo;
import cn.caijiajia.fundwall.common.bo.FundAssetIdBo;
import cn.caijiajia.fundwall.common.req.*;
import cn.caijiajia.fundwall.common.req.fundopen.QueryListFundV2Req;
import cn.caijiajia.fundwall.feignclient.FundWallFeignClient;
import cn.caijiajia.lendengine.bo.BankParamBo;
import cn.caijiajia.lendengine.bo.LightAllBankFeignResult;
import cn.caijiajia.lendengine.bo.LightAllBankParamBo;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEConstants;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.util.AsyncTaskExecutor;
import cn.caijiajia.lendengine.util.DateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.common.constant.BizFlowConstants.*;
import static cn.caijiajia.lendengine.service.lend.light.LightRouteConstants.TC_ALL_BANK_STATUS;

/**
 * 轻资产参数处理服务
 *
 * @author gyk
 * @date 2024/11/12 8:30 PM
 */
@Slf4j
@Service
public class LightLendParamService {


    @Autowired
    private FundWallFeignClient fundWallFeignClient;

    @Autowired
    private FundConfigService fundConfigService;

    @Resource(name = "featureThreadPoolExecutor")
    private Executor featureThreadPoolExecutor;


    /**
     * 加工所有银行信息参数
     *
     * @param processContext 轻量借贷路由上下文，包含基础请求信息
     * @param adBankAssets   审批通过的银行资产列表，用于后续处理
     * @param assetBankMap   assetId和bank code的映射
     */
    public void dealAllBanksInfoParam(ProcessContext<LightLendRouteContext> processContext,
                                      List<Map<String, Object>> adBankAssets,
                                      Map<String, String> assetBankMap) {
        // 如果审批通过的银行资产列表为空，则直接返回，不进行后续操作
        if (CollectionUtils.isEmpty(adBankAssets)) {
            return;
        }

        LightLendRouteContext requestParam = processContext.getRequestParam();
        String uid = requestParam.getLendRouteReq().getUid();
        String bizSerial = requestParam.getLendRouteReq().getBizSerial();
        // 获取头寸资金池
        List<BankParamBo> baseBanks = requestParam.getLightFundInfo().getBaseBanks();
        log.info("dealAllBanksInfoParam-baseBanks:{}", JSON.toJSONString(baseBanks));

        // 遍历准入资金池，初始化相关列表
        List<String> assetIds = Lists.newArrayList();
        List<String> bankCodes = Lists.newArrayList();
        List<BankParamBo> bankParamBos = Lists.newArrayList();
        initParam(adBankAssets, baseBanks, assetIds, bankCodes, bankParamBos);

        // 初始化返回结果
        List<LightAllBankParamBo> result = Lists.newArrayList();
        assetIds.forEach(assetId -> result.add(LightAllBankParamBo.builder().assetId(assetId).build()));

        log.info("【LE交易路由】initAllBanksParam: assetIds-{}，bankCodes-{},bankParamBos-{} ",
                JSON.toJSONString(assetIds), JSON.toJSONString(bankCodes), JSON.toJSONString(bankParamBos));

        // 并行调用，获取数据集
        LightAllBankFeignResult feignResult = queryFeignClientResult(uid, bankParamBos, bizSerial);
        Map<String, CreditInfoMsg> creditInfoResult = feignResult.getCreditInfoResult();
        Map<String, List<GetAvailableStagesResp>> stageInfoResult = feignResult.getStageInfoResult();

        // 资方授信信息查询
        buildCreditInfo(creditInfoResult, result);

        // 资方借款支持期数
        buildAvailableStages(stageInfoResult, result);

        // 借款状态
        buildLoanStatus(result, assetBankMap);

        // 头寸状态
        buildTcStatus(processContext.getFacts().get(TC_ALL_BANK_STATUS), result);
        processContext.getFacts().put(FACTS_ADMISSION_ALL_BANKS_LIST, result);
        processContext.getFacts().put(FACTS_ADMISSION_ALL_BANKS_LIST_STR, JSON.toJSONString(result));
        List<LightAllBankParamBo> lightAllCreditInfo =  buildLightAllBankParam(feignResult,assetIds,bizSerial);
        processContext.getFacts().put(FACTS_ALL_BANKS_CREDIT_INFO_LIST, lightAllCreditInfo);
        processContext.getFacts().put(FACTS_ALL_BANKS_CREDIT_INFO_LIST_STR, JSON.toJSONString(lightAllCreditInfo));

    }

    /**
     * 构建多个资方的头寸状态
     *
     * @param tcObj    用户ID，用于查询用户相关的信用信息
     * @param paramBos 资方参数列表，包含每个资方的特定查询参数
     */
    private void buildTcStatus(Object tcObj, List<LightAllBankParamBo> paramBos) {
        if (Objects.isNull(tcObj)) {
            return;
        }
        Map<String, Integer> tcMap = (Map<String, Integer>) tcObj;
        if (MapUtils.isEmpty(tcMap)) {
            return;
        }
        // 遍历参数对象映射
        paramBos.forEach(value -> {
            // 根据资产ID获取对应的借贷规则
            Integer tc = tcMap.get(value.getAssetId());
            if (Objects.isNull(tc)) {
                return;
            }
            value.setTcStatus(String.valueOf(tc));
        });
    }

    /**
     * 构建轻资产所有银行参数 (新接口数据)
     * 该方法从 FeignClient 返回结果中提取新接口返回的数据，并构建到 LightAllBankParamBo 列表中
     *
     * @param feignResult FeignClient 返回结果，包含新接口的授信信息和可用期数信息
     * @param assetIds    资金包ID列表
     * @return 返回包含新接口数据的 LightAllBankParamBo 列表
     */
    private List<LightAllBankParamBo> buildLightAllBankParam(LightAllBankFeignResult feignResult, List<String> assetIds,String bizSerial) {
        Map<String, FeatureCreditInfoBo> currentCreditInfoResult = feignResult.getCurrentCreditInfoResult();
        Map<String, AvailableStageBo> lightStagesResult = feignResult.getLightStagesResult();

        // 如果获取不到结果 则打印异常告警
        if (MapUtils.isEmpty(currentCreditInfoResult) || MapUtils.isEmpty(lightStagesResult)) {
            LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.LIGHT_ROUTE_ASSET_CREDIT_FEATURE_RESULT_EMPTY.getMsg(), bizSerial));
        }

        // 遍历所有 assetId，构建 LightAllBankParamBo
        List<LightAllBankParamBo> result = assetIds.stream()
                .map(assetId -> buildSingleBankParam(assetId, currentCreditInfoResult, lightStagesResult))
                .collect(Collectors.toList());

        log.info("【LE交易路由】buildLightAllBankParam 完成: 共构建 {} 个资方数据", result.size());
        return result;
    }

    /**
     * 构建单个资方的银行参数
     *
     * @param assetId                 资方ID
     * @param currentCreditInfoResult 授信信息结果集
     * @param lightStagesResult       可用期数结果集
     * @return 单个资方的银行参数对象
     */
    private LightAllBankParamBo buildSingleBankParam(String assetId,
                                                     Map<String, FeatureCreditInfoBo> currentCreditInfoResult,
                                                     Map<String, AvailableStageBo> lightStagesResult) {
        LightAllBankParamBo paramBo = LightAllBankParamBo.builder()
                .assetId(assetId)
                .build();

        // 设置授信信息
        fillCreditInfo(paramBo, currentCreditInfoResult);

        // 设置可用期数
        fillAvailableStages(paramBo, lightStagesResult);

        return paramBo;
    }

    /**
     * 填充授信信息到参数对象
     *
     * @param paramBo                 目标参数对象
     * @param currentCreditInfoResult 授信信息结果集
     */
    private void fillCreditInfo(LightAllBankParamBo paramBo,
                                Map<String, FeatureCreditInfoBo> currentCreditInfoResult) {
        if (MapUtils.isEmpty(currentCreditInfoResult)) {
            return;
        }

        FeatureCreditInfoBo creditInfo = currentCreditInfoResult.get(paramBo.getAssetId());
        if (creditInfo == null) {
            return;
        }

        // 设置授信额度
        if (creditInfo.getCreditLimit() != null) {
            paramBo.setCreditLimit(String.valueOf(creditInfo.getCreditLimit()));
        }
        // 设置可用额度
        if (creditInfo.getCreditAvailAmount() != null) {
            paramBo.setCreditAvailAmount(String.valueOf(creditInfo.getCreditAvailAmount()));
        }
        // 设置贷款利率
        if (creditInfo.getLoanInterestRate() != null) {
            paramBo.setLoanInterestRate(creditInfo.getLoanInterestRate());
        }
        // 设置授信时间
        paramBo.setCreditStartTime(creditInfo.getCreditStartTime());
        paramBo.setCreditEndDate(creditInfo.getCreditEndDate());
        // 设置账户状态
        if (creditInfo.getCreditAccountStatus() != null) {
            paramBo.setCreditAccountStatus(creditInfo.getCreditAccountStatus() ? LEConstants.STRING_TRUE : LEConstants.STRING_FALSE);
        }
    }

    /**
     * 填充可用期数到参数对象
     *
     * @param paramBo           目标参数对象
     * @param lightStagesResult 可用期数结果集
     */
    private void fillAvailableStages(LightAllBankParamBo paramBo,
                                     Map<String, AvailableStageBo> lightStagesResult) {
        if (MapUtils.isEmpty(lightStagesResult)) {
            return;
        }

        AvailableStageBo stageBo = lightStagesResult.get(paramBo.getAssetId());
        if (stageBo != null && CollectionUtils.isNotEmpty(stageBo.getPeriodAmountMappingFromBg())) {
            paramBo.setPeriodAmountMappingFromBg(stageBo.getPeriodAmountMappingFromBg());
        }
    }

    /**
     * 查询多个资方的准入和信用信息
     * 该方法通过Feign客户端异步查询不同资方的信用准入结果、信用信息和借款支持期数，并将这些信息汇总返回
     *
     * @param uid          用户ID，用于查询用户相关的信用信息
     * @param bankParamBos 资方参数列表，包含每个资方的特定查询参数
     * @param bizSerial    流水，用于日志记录和追踪
     * @return 返回包含各资方信用准入结果、信用信息和借款支持期数的LightAllBankFeignResult对象
     */
    private LightAllBankFeignResult queryFeignClientResult(String uid, List<BankParamBo> bankParamBos, String bizSerial) {
        // 使用通用异步任务执行器并行调用多个接口,使用自定义线程池 featureThreadPoolExecutor
        Map<String, Object> results = AsyncTaskExecutor.create(bizSerial, featureThreadPoolExecutor)
                // 旧接口: 获取资方授信信息
                .addTask("creditInfo", () -> queryCreditInfoByBankList(bankParamBos, uid))
                // 旧接口: 获取资方借款支持期数
                .addTask("stageInfo", () -> getAvailableStagesByBankList(bankParamBos, uid))
                // 新接口: 获取资方当前授信信息
                .addTask("currentCreditInfo", () -> queryCurrentLightAssetCreditInfo(bankParamBos, uid, bizSerial))
                // 新接口: 获取资方可用期数
                .addTask("lightStages", () -> getLightAssetAvailableStages(bankParamBos, uid, bizSerial))
                .executeAndGetResults();

        // 组装结果
        LightAllBankFeignResult feignResult = new LightAllBankFeignResult();
        feignResult.setCreditInfoResult((Map<String, CreditInfoMsg>) results.get("creditInfo"));
        feignResult.setStageInfoResult((Map<String, List<GetAvailableStagesResp>>) results.get("stageInfo"));
        feignResult.setCurrentCreditInfoResult((Map<String, FeatureCreditInfoBo>) results.get("currentCreditInfo"));
        feignResult.setLightStagesResult((Map<String, AvailableStageBo>) results.get("lightStages"));

        return feignResult;
    }

    private void initParam(List<Map<String, Object>> adBankAssets, List<BankParamBo> baseBanks, List<String> assetIds,
                           List<String> bankCodes, List<BankParamBo> bankParamBos) {
        adBankAssets.forEach(map -> {
            String assetId = String.valueOf(map.get(BizFlowConstants.FACTS_ASSET_ID));
            BankParamBo bankParam = baseBanks.stream().filter(bankParamBo -> assetId.equals(bankParamBo.getAssetId()))
                    .findFirst().orElse(null);
            if (null == bankParam) {
                return;
            }
            bankCodes.add(bankParam.getBank());
            assetIds.add(assetId);
            bankParamBos.add(bankParam);
        });
    }


    /**
     * 根据借贷规则构建贷款状态
     * 此方法用于将给定的银行参数对象与借贷规则匹配，以设置正确的贷款状态
     * 它通过遍历参数对象，并根据资产ID从借贷规则映射中获取对应的规则
     * 如果找到对应的规则，则根据规则的贷款状态设置参数对象的贷款状态
     *
     * @param paramBos    参数对象的映射，键为资产ID，值为参数对象
     * @param assetBankMap 借贷规则的映射，键为资产ID，值为借贷规则
     */
    private void buildLoanStatus(List<LightAllBankParamBo> paramBos, Map<String, String> assetBankMap) {
        // 遍历参数对象映射
        paramBos.forEach(value -> {
            // 根据资产ID获取对应的借贷规则
            String bank = assetBankMap.get(value.getAssetId());
            // 如果找到了对应的借贷规则
            if (StringUtils.isNotBlank(bank)) {
                FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bank, value.getAssetId());
                // 根据借贷规则的贷款状态设置参数对象的贷款状态
                value.setLoanStatus(LightRouteConstants.LOAN_STATUS.equals(lendConfig.getFundBasicConfigModule().getLoanStatus())
                        ? LEConstants.STRING_TRUE : LEConstants.STRING_FALSE);
            }
        });
    }


    /**
     * 构建可用阶段信息
     * 根据银行参数列表和参数映射，获取并设置每个银行的可用阶段列表
     *
     * @param stringListMap 下游返回结果集
     * @param paramBos      参数映射，用于存储和查询银行的详细参数
     */
    private void buildAvailableStages(Map<String, List<GetAvailableStagesResp>> stringListMap,
                                      List<LightAllBankParamBo> paramBos) {
        if (MapUtils.isEmpty(stringListMap)) {
            return;
        }
        paramBos.forEach(value -> {
            List<GetAvailableStagesResp> stagesRespList = stringListMap.get(value.getAssetId());
            if (CollectionUtils.isNotEmpty(stagesRespList)) {
                value.setPeriodAmountMappingFromBg(stagesRespList);
                List<String> stageList = stagesRespList.stream()
                        .map(GetAvailableStagesResp::getKey).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(stageList)) {
                    value.setSupportStageList(String.join(",", stageList));
                }
            }
        });
    }


    /**
     * 构建信用信息
     * 根据银行参数列表和用户ID查询信用信息，并将信用信息设置到参数BO中
     *
     * @param stringCreditInfoMsgMap 下游返回结果集
     * @param paramBos               包含银行参数的映射，键为银行标识，值为对应的参数BO
     */
    private void buildCreditInfo(Map<String, CreditInfoMsg> stringCreditInfoMsgMap,
                                 List<LightAllBankParamBo> paramBos) {
        if (MapUtils.isEmpty(stringCreditInfoMsgMap)) {
            return;
        }
        // 遍历参数BOs，为每个银行设置信用信息
        paramBos.forEach(value -> {
            String assetId = value.getAssetId();
            // 从查询结果中获取当前银行的信用信息
            CreditInfoMsg creditInfoMsg = stringCreditInfoMsgMap.get(assetId);
            if (null == creditInfoMsg) {
                return;
            }
            // 设置可用信用额度和总信用额度
            if (creditInfoMsg.getCreditAvailableLimit() != null) {
                value.setCreditAvailAmount(String.valueOf(creditInfoMsg.getCreditAvailableLimit()));
            }
            if (creditInfoMsg.getCreditLimit() != null) {
                value.setCreditLimit(String.valueOf(creditInfoMsg.getCreditLimit()));
            }

            // 如果资金利率不为空，则设置贷款利率，乘以100转换为百分比形式
            if (null != creditInfoMsg.getFundInterestRate()) {
                value.setLoanInterestRate(creditInfoMsg.getFundInterestRate()
                        .multiply(new BigDecimal("100")).toString());
            }

            // 如果信用开始时间不为空，则设置信用开始时间
            if (null != creditInfoMsg.getCreditAt()) {
                value.setCreditStartTime(DateUtil.convert2Str(creditInfoMsg.getCreditAt(), DateUtil.N_Y_R));
            }

            // 如果信用结束时间不为空，则设置信用结束时间
            if (null != creditInfoMsg.getCreditEndAt()) {
                value.setCreditEndDate(DateUtil.convert2Str(creditInfoMsg.getCreditEndAt(), DateUtil.N_Y_R));
            }

            // 根据账户状态设置信用账户状态，"0"表示正常
            value.setCreditAccountStatus("0".equals(creditInfoMsg.getAccountStatus()) ? LEConstants.STRING_TRUE : LEConstants.STRING_FALSE);
        });
    }

    /**
     * 根据银行列表查询信用信息
     * <p>
     * 本方法通过调用远程服务查询用户的信用信息，具体步骤如下：
     * 1. 将银行参数列表转换为信用信息请求列表
     * 2. 构建查询信用信息的请求对象
     * 3. 调用远程服务获取信用信息，并记录日志
     * 4. 返回信用信息的映射表
     *
     * @param bankParamBos 银行参数列表，包含需要查询的银行信息和资产ID
     * @param uid          用户ID，用于查询信用信息
     * @return 返回一个映射表，键为银行名称，值为信用信息消息
     */
    private Map<String, CreditInfoMsg> queryCreditInfoByBankList(List<BankParamBo> bankParamBos, String uid) {
        // 将银行参数列表转换为信用信息请求列表，便于后续的批量查询
        List<CreditInfoReq> creditInfoReqs = bankParamBos.stream().map(bankParamBo -> CreditInfoReq.builder()
                .fund(bankParamBo.getBank())
                .assetId(bankParamBo.getAssetId())
                .build()).collect(Collectors.toList());

        // 构建查询信用信息的请求对象，包含所有需要查询的信用信息和用户ID
        QueryCreditInfosReq queryCreditInfosReq = QueryCreditInfosReq.builder()
                .creditInfoReqs(creditInfoReqs).uid(uid).build();

        // 调用远程服务，根据构建的请求对象查询信用信息，并接收返回的信用信息映射表
        return fundWallFeignClient.queryCreditInfoByBankList(queryCreditInfosReq);
    }

    /**
     * 根据银行列表获取可用阶段
     * 该方法通过调用fundWallFeignClient查询每个银行的可用阶段，用于后续处理和展示
     *
     * @param bankParamBos 包含银行参数的列表，用于构建查询请求
     * @param uid          用户ID，用于查询请求
     * @return 返回一个映射，键是银行标识，值是该银行的可用阶段列表
     */
    private Map<String, List<GetAvailableStagesResp>> getAvailableStagesByBankList(List<BankParamBo> bankParamBos, String uid) {
        // 将银行参数列表转换为查询资金列表请求对象列表
        List<QueryListFundV2Req> queryListFundV2ReqList = bankParamBos.stream()
                .map(bankParamBo -> QueryListFundV2Req.builder()
                        .fund(bankParamBo.getBank()).assetId(bankParamBo.getAssetId()).build()).collect(Collectors.toList());

        // 构建查询可用阶段的请求对象
        QueryAvailableStagesReq queryAvailableStagesReq = QueryAvailableStagesReq.builder()
                .queryListFundV2ReqList(queryListFundV2ReqList).uid(uid).build();

        // 调用服务获取按银行列表划分的可用阶段映射
        return fundWallFeignClient.getAvailableStagesByBankList(queryAvailableStagesReq);
    }

    /**
     * 查询轻资产当前授信信息 (新接口)
     * 该方法通过调用 FundWallFeignClient.queryCurrentLightAssetCreditInfo 接口
     * 获取多个资方的当前授信状态信息
     *
     * @param bankParamBos 银行参数列表，包含需要查询的银行信息和资产ID
     * @param uid          用户ID，用于查询信用信息
     * @param bizSerial    业务流水号，用于日志追踪
     * @return 返回一个映射表，键为资方标识，值为授信信息
     */
    private Map<String, FeatureCreditInfoBo> queryCurrentLightAssetCreditInfo(List<BankParamBo> bankParamBos, String uid, String bizSerial) {
        try {
            // 将银行参数列表转换为资方ID列表
            List<FundAssetIdBo> assetIdList = bankParamBos.stream()
                    .map(bankParamBo -> FundAssetIdBo.builder()
                            .fund(bankParamBo.getBank())
                            .assetId(bankParamBo.getAssetId())
                            .build())
                    .collect(Collectors.toList());

            // 构建请求对象并调用接口
            LightAssetCommonFeatureReq request = LightAssetCommonFeatureReq.builder()
                    .uid(uid)
                    .assetIdList(assetIdList)
                    .build();

            Map<String, FeatureCreditInfoBo> result = fundWallFeignClient.queryCurrentLightAssetCreditInfo(request);

            log.info("【LE交易路由】queryCurrentLightAssetCreditInfo 返回: uid-{}, bizSerial-{}, result-{}",
                    uid, bizSerial, JSON.toJSONString(result));

            return result;
        } catch (Exception e) {
            log.error("【LE交易路由】查询当前授信信息异常: uid-{}, bizSerial-{}", uid, bizSerial, e);
            return new HashMap<>();
        }
    }

    /**
     * 获取轻资产可用期数 (新接口)
     * 该方法通过调用 FundWallFeignClient.getLightAssetAvailableStages 接口
     * 获取多个资方的可借款期数信息
     *
     * @param bankParamBos 银行参数列表，包含需要查询的银行信息和资产ID
     * @param uid          用户ID，用于查询请求
     * @param bizSerial    业务流水号，用于日志追踪
     * @return 返回一个映射表，键为资方标识，值为可用期数信息
     */
    private Map<String, AvailableStageBo> getLightAssetAvailableStages(List<BankParamBo> bankParamBos, String uid, String bizSerial) {
        try {
            // 将银行参数列表转换为资方ID列表
            List<FundAssetIdBo> assetIdList = bankParamBos.stream()
                    .map(bankParamBo -> FundAssetIdBo.builder()
                            .fund(bankParamBo.getBank())
                            .assetId(bankParamBo.getAssetId())
                            .build())
                    .collect(Collectors.toList());


            // 构建请求对象并调用接口
            LightAssetCommonFeatureReq request = LightAssetCommonFeatureReq.builder()
                    .uid(uid)
                    .assetIdList(assetIdList)
                    .build();

            Map<String, AvailableStageBo> result = fundWallFeignClient.getLightAssetAvailableStages(request);

            log.info("【LE交易路由】getLightAssetAvailableStages 返回: uid-{}, bizSerial-{}, result-{}",
                    uid, bizSerial, JSON.toJSONString(result));

            return result;
        } catch (Exception e) {
            log.error("【LE交易路由】获取可用期数异常: uid-{}, bizSerial-{}", uid, bizSerial, e);
            return new HashMap<>();
        }
    }


    /**
     * 根据银行列表和用户ID查询撞库结果
     * <p>
     * 容错策略：如果撞库接口异常，返回空Map，让所有银行默认放行
     *
     * @param banks 需要查询的银行列表
     * @param uid   用户ID
     * @param accessSerialNo 撞库流水号
     * @return 返回一个映射，键是银行名称；接口异常时返回空Map
     */
    public Map<String, String> queryCreditAccessByBankList(List<String> banks, String uid, String accessSerialNo) {
        try {
            banks = banks.stream().distinct().collect(Collectors.toList());
            // 构造查询信用访问权限的请求对象
            QueryCreditAccessReq queryCreditAccessReq = QueryCreditAccessReq.builder()
                    .bankList(banks)
                    .accessSerialNo(accessSerialNo) //撞库流水号 资金用于统计撞库次数
                    .uid(uid)
                    .build();

            // 调用Feign客户端方法，查询撞库结果
            return fundWallFeignClient.queryCreditAccessByBankList(queryCreditAccessReq);
        } catch (Exception e) {
            // 撞库接口异常时，默认放行（返回空Map）
            log.error("【LE交易路由】撞库接口调用异常，默认放行: uid-{}, accessSerialNo-{}, banks-{}",
                    uid, accessSerialNo, JSON.toJSONString(banks), e);
            return new HashMap<>();
        }
    }

    /**
     * 查询轻资产授信信息 (并行调用新接口)
     * 该方法通过并行调用获取授信信息和可用期数,并整合返回结果
     *
     * @param bankParamBos 银行参数列表，包含需要查询的银行信息和资产ID
     * @param uid          用户ID
     * @param bizSerial    业务流水号
     * @return 返回包含授信信息和可用期数的结果列表
     */
    public List<LightAllBankParamBo> queryLightCreditInfo(List<BankParamBo> bankParamBos, String uid, String bizSerial) {
        // 参数校验
        if (CollectionUtils.isEmpty(bankParamBos) || StringUtils.isBlank(uid)) {
            log.warn("【LE交易路由】queryLightCreditInfo 参数为空: uid-{}, bizSerial-{}, bankParamBos-{}",
                    uid, bizSerial, JSON.toJSONString(bankParamBos));
            return Lists.newArrayList();
        }

        // 并行查询授信信息和可用期数
        LightAllBankFeignResult feignResult = queryLightAssetInfoInParallel(bankParamBos, uid, bizSerial);

        // 提取资金包列表
        List<String> assetIds = bankParamBos.stream()
                .map(BankParamBo::getAssetId)
                .collect(Collectors.toList());

        // 整合结果
        return buildLightAllBankParam(feignResult, assetIds, bizSerial);
    }

    /**
     * 并行查询轻资产授信信息和可用期数
     * 使用 AsyncTaskExecutor 并行调用两个接口
     *
     * @param bankParamBos 银行参数列表
     * @param uid          用户ID
     * @param bizSerial    业务流水号
     * @return 包含两个接口查询结果的对象
     */
    private LightAllBankFeignResult queryLightAssetInfoInParallel(List<BankParamBo> bankParamBos, String uid, String bizSerial) {
        // 使用 AsyncTaskExecutor 并行调用两个新接口
        Map<String, Object> results = AsyncTaskExecutor.create(bizSerial, featureThreadPoolExecutor)
                // 新接口: 获取资方当前授信信息
                .addTask("currentCreditInfo", () -> queryCurrentLightAssetCreditInfo(bankParamBos, uid, bizSerial))
                // 新接口: 获取资方可用期数
                .addTask("lightStages", () -> getLightAssetAvailableStages(bankParamBos, uid, bizSerial))
                .executeAndGetResults();

        // 组装结果
        LightAllBankFeignResult feignResult = new LightAllBankFeignResult();
        feignResult.setCurrentCreditInfoResult((Map<String, FeatureCreditInfoBo>) results.get("currentCreditInfo"));
        feignResult.setLightStagesResult((Map<String, AvailableStageBo>) results.get("lightStages"));

        log.info("【LE交易路由】并行查询完成: uid-{}, bizSerial-{}, currentCreditInfoSize-{}, lightStagesSize-{}",
                uid, bizSerial,
                feignResult.getCurrentCreditInfoResult() != null ? feignResult.getCurrentCreditInfoResult().size() : 0,
                feignResult.getLightStagesResult() != null ? feignResult.getLightStagesResult().size() : 0);

        return feignResult;
    }

}
