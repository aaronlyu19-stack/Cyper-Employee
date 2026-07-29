package cn.caijiajia.lendengine.service.lend.v4.service;

import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.bo.LendPlanResp;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.*;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.EquityConf;
import cn.caijiajia.lendengine.configuration.LendRouteV4Config;
import cn.caijiajia.lendengine.constant.LeBizActionCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitorLendRouteV4;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.SwitchConfigService;
import cn.caijiajia.lendengine.lendcommonservice.service.featurehub.FeatureHubService;
import cn.caijiajia.lendengine.lendcommonservice.service.middleware.logmonitor.lendfirstbarrier.LendFirstNodeCode;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.availablelimit.IAvailableLimitService;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.kafka.KafkaTrackUtil;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3Service;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.dto.output.LendMatchV2Output;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Resp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service.CustomerStrategyV4Service;
import cn.caijiajia.lendengine.service.lend.v4.service.probizblock.ProductBizBlockV4Service;
import cn.caijiajia.lendengine.service.lend.v4.service.riskbizblock.RiskBizBlockV4Service;
import cn.caijiajia.lendengine.service.lend.v4.util.LendMatchV2Builder;
import cn.caijiajia.lendengine.service.lendplan.LendPlanOptimizationManage;
import cn.caijiajia.lendengine.service.repository.lendexecutionitem.LendExecutionItemV4Repository;
import cn.caijiajia.lendengine.service.tracking.TrackingService;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.FeignProxyHelper;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.LightUtils;
import cn.caijiajia.lendfacade.common.constans.ErrorCode;
import cn.caijiajia.lendfacade.common.util.LendExceptionUtils;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.tradecommon.logmonitor.service.TraceMonitor;
import cn.caijiajia.tradecommon.logmonitor.service.barriertrack.StepBarrierTracker;
import cn.caijiajia.tradecommon.logmonitor.util.TraceLogData;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;

import static cn.caijiajia.lendengine.common.constant.MagicQueryConstants.*;
import static cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService.FEE_PACKAGE_PRODUCT_CLASS;
import static cn.caijiajia.lendengine.service.lend.v4.util.LendMatchV2Builder.*;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class LendMatchV2Service {

    @Autowired
    private ProductConfigProvider productConfigProvider;

    @Autowired
    private LendRouteV3Service lendRouteV3Service;

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private LendPropertyValidator validator;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private RiskBizBlockV4Service riskBizBlockV4Service;

    @Autowired
    private CustomerStrategyV4Service customerStrategyV4Service;

    @Autowired
    private LendExecutionItemV4Repository lendExecutionItemV4Repository;

    @Autowired
    private LightLendRouteService lightLendRouteService;

    @Resource(name = "routerExecutor")
    private ThreadPoolTaskExecutor routerExecutor;

    @Autowired
    private ILendBizCacheOperation lendBizCacheOperation;

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Autowired
    private ProductBizBlockV4Service productBizBlockV4Service;

    @Autowired
    private LendBizBlockService lendBizBlockService;

    @Autowired
    private Configs configs;

    @Autowired
    private IAvailableLimitService availableLimitService;

    @Autowired
    private FeatureHubService featureHubService;

    @Autowired
    @Qualifier("asyncSaveMatchLogThreadPoolExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private TrackingService trackingService;

    @Autowired
    private EquityService equityService;

    @Autowired
    private LendPlanOptimizationManage lendPlanOptimizationManage;

    @Autowired
    protected DistributedLock distributedLock;

    public LendMatchV2Output lendMatchV2(LendMatchV2Input lendMatchV2Input) {
        LendMatchV2Output lendMatchV2Output = new LendMatchV2Output();
        lendMatchV2Output.setLendType(lendMatchV2Input.getLendType().name());
        lendMatchV2Output.success();
        try {
            // 异步处理
            asyncProcess(lendMatchV2Input);

            // 处理借款埋点信息
            doFlowTrace(lendMatchV2Input);

            // 执行借款撮合
            doLendMatchV2(lendMatchV2Input, lendMatchV2Output);

            return lendMatchV2Output;
        } catch (Exception e) {
            LELog.warn(log, e, () -> "lendMatchV2接口调用发生异常");
            lendMatchV2Output.fail(e);
            return lendMatchV2Output;
        } finally {
            TraceMonitor.setExtensionPoint(lendMatchV2Input.getTraceSerial(), "assetType", lendMatchV2Input.getAssetType());
        }
    }

    /**
     * 异步处理：缓存预热、数据加载等
     *
     * @param lendMatchV2Input 借款撮合参数
     */
    private void asyncProcess(LendMatchV2Input lendMatchV2Input) {
        try {
            CompletableFuture.runAsync(() -> {
                if (AssetTypeEnum.HEAVY.equals(lendMatchV2Input.getAssetType()) && !LendSourceService.isApi(lendMatchV2Input.getLendSource())) {
                    // 加载权益配置
                    equityService.getHeavyEquityConf(lendMatchV2Input.getBizSerial(), lendMatchV2Input.getUid(), FEE_PACKAGE_PRODUCT_CLASS);
                }
            }, threadPoolTaskExecutor);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("异步处理异常", lendMatchV2Input.getBizSerial()));
        }
    }


    /**
     * 打印借款埋点信息
     *
     * @param lendMatchV2Input 借款撮合参数
     */
    private void doFlowTrace(LendMatchV2Input lendMatchV2Input) {
        try {
            String userflowId = ParameterThreadLocal.getUserflowId();
            CompletableFuture.runAsync(() -> {
                String data;
                if (AssetTypeEnum.HEAVY.equals(lendMatchV2Input.getAssetType())) {
                    data = featureHubService.getFeatureHub(FeatureHubLabelEnum.SJS_XWD_ZSY_ZZC, lendMatchV2Input.getUid()).orElse("0");
                } else {
                    data = "light";
                }
                loanMapService.lendMatchSjs(lendMatchV2Input.getUid(), lendMatchV2Input.getBizSerial(), data, userflowId);

            }, threadPoolTaskExecutor);
        } catch (Exception e) {
            LELog.warn(log, e, () -> "打印借款埋点信息异常");
        }
    }


    /**
     * 执行借款撮合逻辑
     *
     * @param lendMatchV2Input 借款撮合请求参数
     * @param output           借款撮合结果
     * @return 借款撮合结果
     */
    public LendMatchV2Output doLendMatchV2(LendMatchV2Input lendMatchV2Input, LendMatchV2Output output) {

        // 组装借款撮合入参
        assembleLendMatchV2Input(lendMatchV2Input);

        // 参数校验
        validator.validate(lendMatchV2Input);

        LendRouteV4Config lendRouteV4Config = configFunctions.lendRouteV4Config();
        if (AssetTypeEnum.LIGHT.equals(lendMatchV2Input.getAssetType())) {
            // 处理轻资产逻辑
            return lightProcessV2(lendMatchV2Input, lendRouteV4Config, output);
        } else {
            // 处理重资产逻辑
            return heavyProcess(lendMatchV2Input, lendRouteV4Config, output);
        }
    }

    /**
     * @param lendMatchV2Input  借款撮合请求参数
     * @param lendRouteV4Config 借款路由配置参数
     * @param output            借款撮合返回信息
     * @return 借款撮合返回信息
     */
    private LendMatchV2Output lightProcessV2(LendMatchV2Input lendMatchV2Input, LendRouteV4Config lendRouteV4Config, LendMatchV2Output output) {

        // 获取用户TC额度账户信息
        UserLimitAccount limitAccount = loanMapService.lightAccount(() -> fetchAndCheckUserLimit(lendMatchV2Input, lendRouteV4Config), lendMatchV2Input.getUid(), lendMatchV2Input.getBizSerial());

        // 轻资产额度账户校验
        boolean hasLightAccount = judgeHasLightAccount(lendMatchV2Input, limitAccount);

        // 存在额度账户时查询是否风险阻断
        if (hasLightAccount) {
            // 获取风险补件项
            LendRiskBlockOutputForLendMatch blockItem = lendRiskBlockOutputItem(lendMatchV2Input, lendRouteV4Config, output);
            if (LendRiskBlockType.BLOCK == blockItem.getRiskBlockType()) {
                StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_riskBizBlock_barrier);
                return output;
            }
        }

        // 获取产品补件项
        LendRiskBlockOutputForLendMatch blockItem = productBizBlockV4Service.doProductBlockSupplementForLendMatch(lendMatchV2Input);
        output.setLendRiskBlockOutput(lendBizBlockService.mergeExcludeAndAssembleBlockOutput(Arrays.asList(blockItem, output.getLendRiskBlockOutput())));
        StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_lendRoute_barrier);

        // 执行轻资产借款路由
        LendRouteV3Resp lendRouteV3Resp = loanMapService.lightRouteStrategy(() -> handleLightRoute(lendMatchV2Input, hasLightAccount), lendMatchV2Input.getUid(), lendMatchV2Input.getBizSerial());

        // 解析组装路由返回结果
        assembleLendMatchV2Output4LightRoute(output, lendRouteV3Resp, hasLightAccount);

        // 打印借款第一步结束埋点
        StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_end);
        return output;
    }

    /**
     * 获取风险阻断信息
     *
     * @param lendMatchV2Input  借款撮合请求参数
     * @param lendRouteV4Config 借款路由配置参数
     * @param output            借款撮合返回信息
     * @return 风险补件信息
     */
    private LendRiskBlockOutputForLendMatch lendRiskBlockOutputItem(LendMatchV2Input lendMatchV2Input, LendRouteV4Config lendRouteV4Config, LendMatchV2Output output) {

        // 调用风控阻断接口
        LendRiskBlockOutputForLendMatch lendRiskBlockOutput = riskBizBlockV4Service.riskBizBlockForLendMatchV2(lendMatchV2Input, lendRouteV4Config);

        // 组装阻断项信息
        LendMatchV2Builder.assembleForBusinessExecutionItem(lendRiskBlockOutput);
        output.setLendRiskBlockOutput(lendRiskBlockOutput);

        // 打印阻断项信息
        LeLogMonitorLendRouteV4.riskBlockForLendMatchV2(lendRiskBlockOutput, lendMatchV2Input);

        // 阻断项信息落表
        lendExecutionItemV4Repository.saveRiskExecutionItemForLendMatchV2(lendRiskBlockOutput, lendMatchV2Input);
        return lendRiskBlockOutput;
    }

    /**
     * @param lendMatchV2Input 借款撮合请求参数
     * @param userLimitAccount 用户TC额度账户信息
     * @return 用户是否存在轻资产账户
     */
    private boolean judgeHasLightAccount(LendMatchV2Input lendMatchV2Input, UserLimitAccount userLimitAccount) {
        boolean hasLightAccount = true;
        if (userLimitAccount == null) {
            if (switchConfigService.lendMatchLimitSwitch(SwitchConfigService.TT_CHECK_OFFLINE, lendMatchV2Input.getUid())) {
                // 去掉tt额度账户的判断逻辑，仅当无TC不允许预借款时抛出无额度账户异常
                if (Boolean.TRUE.equals(lendMatchV2Input.getRejectLightPreLoan())) {
                    throw LendExceptionUtils.newClientException(ErrorCode.QUERY_ACCOUNT_LIMIT_ERROR);
                }
                hasLightAccount = false;
            } else {
                // 判断是否有轻资产账户
                hasLightAccount = availableLimitService.hasLightAccount(lendMatchV2Input.getUid());
                if (Boolean.TRUE.equals(lendMatchV2Input.getRejectLightPreLoan()) || hasLightAccount) {
                    trackingService.trackingLendMatchCommonRecord(lendMatchV2Input, LeBizActionCode.TRADE_LEND_FIRST_ACCOUNT);
                    throw LendExceptionUtils.newClientException(ErrorCode.QUERY_ACCOUNT_LIMIT_ERROR);
                }
            }
        }
        return hasLightAccount;
    }

    /**
     * 重资产借款撮合逻辑
     *
     * @param lendMatchV2Input  借款撮合参数
     * @param lendRouteV4Config 借款撮合相关配置参数
     * @param output            借款撮合结果数据
     * @return 借款撮合结果
     */
    private LendMatchV2Output heavyProcess(LendMatchV2Input lendMatchV2Input, LendRouteV4Config lendRouteV4Config, LendMatchV2Output output) {

        // 预借款时可用额度为空
        Integer availableLimit = null;
        Integer customerAvailableLimit = null;
        Future<UserLimitAccount> userLimitAccountFuture;

        Future<LendPlanResp> lendPlanResp = callLendPlan(lendMatchV2Input);
        // 非预借款流程查询额度&风险补件项信息
        if (LendTypeCode.notPreLoan(lendMatchV2Input.getLendType())) {
            // 获取额度信息
            userLimitAccountFuture = routerExecutor.submit(() ->
                    FeignProxyHelper.requestWithTimeCost(() -> getUserLimitAccount(lendMatchV2Input, lendRouteV4Config),
                    lendMatchV2Input.getBizSerial(), LendNodeName.QUERY_LIMIT_NODE, lendMatchV2Input));

            // 获取风险补件项
            LendRiskBlockOutputForLendMatch lendRiskBlockOutput = FeignProxyHelper.requestWithTimeCost(() -> handleLendRiskBlock(lendMatchV2Input, lendRouteV4Config, output), lendMatchV2Input.getBizSerial(), LendNodeName.DO_RISK_BLOCK_NODE, lendMatchV2Input);
            if (LendRiskBlockType.BLOCK == lendRiskBlockOutput.getRiskBlockType()) {
                StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_riskBizBlock_barrier);
                return output;
            }
            try {
                UserLimitAccount userLimitAccount = userLimitAccountFuture.get();
                TraceMonitor.addStep(lendMatchV2Input.getTraceSerial(), TraceNodeConstants.AVAILABLE_LIMIT_CHECK);
                log.info("借款撮合获取额度信息:{}", JSON.toJSONString(userLimitAccount));
                availableLimit = userLimitAccount.getAvailableLimit();
                customerAvailableLimit = userLimitAccount.getCustomerAvailableLimit();
            } catch (Exception e) {
                LELog.warn(log, e, () -> LogPayLoad.of("获取额度异常", lendMatchV2Input.getBizSerial()));
                if (e instanceof ExecutionException && e.getCause() instanceof RuntimeException) {
                    throw (RuntimeException) e.getCause();
                }
                // 获取额度同步重试
                FeignProxyHelper.requestWithTimeCost(() -> getUserLimitAccount(lendMatchV2Input, lendRouteV4Config),
                        lendMatchV2Input.getBizSerial(), LendNodeName.QUERY_LIMIT_NODE, lendMatchV2Input);
            }
        }

        // 获取产品补件项组装补件信息
        handleProductBlockSupplement(lendMatchV2Input, output);

        // 重资产借款方案撮合：将借款方案异步执行器传入
        CustomerStrategyV4Resp strategyV4Resp = handleHeavyLendMatch(lendMatchV2Input, lendRouteV4Config, output, availableLimit, customerAvailableLimit, lendPlanResp);

        // 重资产额度校验
        customerStrategyV4Service.checkForCustomerStrategyHeavy(lendMatchV2Input.getUid(), availableLimit, strategyV4Resp, lendMatchV2Input.getLendType(), customerAvailableLimit);
        // 埋点
        StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_end);
        // 执行异步路由
        asyncDefaultUserPlanLendRoute(lendMatchV2Input, output);
        return output;

    }

    /**
     * 处理重资产借款撮合
     *
     * @param lendMatchV2Input       借款撮合请求入参
     * @param lendRouteV4Config      借款路由配置参数
     * @param output                 借款撮合返回
     * @param availableLimit         用户可用额度
     * @param customerAvailableLimit 对客可用额度
     * @param lendPlanResp           借款方案异步执行结果
     * @return 借款撮合结果信息
     */
    private CustomerStrategyV4Resp handleHeavyLendMatch(LendMatchV2Input lendMatchV2Input, LendRouteV4Config lendRouteV4Config, LendMatchV2Output output, Integer availableLimit, Integer customerAvailableLimit, Future<LendPlanResp> lendPlanResp) {
        KafkaTrackUtil.startNode(lendMatchV2Input.getBizSerial(), LendNodeName.DO_PRODUCT_SCHEME_NODE);
        CustomerStrategyV4Req customerStrategyV4Req = buildCustomerStrategyV2Req(lendMatchV2Input, customerAvailableLimit, lendPlanResp);

        CustomerStrategyV4Resp strategyV2Resp = customerStrategyV4Service.fetchCustomerStrategyV2ForLendMatchV2(customerStrategyV4Req, lendRouteV4Config);
        // 构建返回
        assembleLendMatchV2Output(output, strategyV2Resp, lendMatchV2Input.getLendSource(), lendMatchV2Input.getBizType(), availableLimit);
        KafkaTrackUtil.sendCostTimeNode(lendMatchV2Input.getBizSerial(), LendNodeName.DO_PRODUCT_SCHEME_NODE, lendMatchV2Input);
        // 打印
        TraceMonitor.addStep(lendMatchV2Input.getTraceSerial(), TraceNodeConstants.MARKETING_STRATEGY);
        return strategyV2Resp;
    }

    /**
     * 重资产借款方案获取
     *
     * @param lendMatchV2Input       借款撮合请求入参
     * @return 重资产借款方案
     */
    private Future<LendPlanResp> callLendPlan(LendMatchV2Input lendMatchV2Input) {
        CustomerStrategyV4Req customerStrategyV4Req = buildCustomerStrategyV2Req(lendMatchV2Input, null, null);
        String requestChannel = ParameterThreadLocal.getRequestChannel();
        Integer borrowVersion = ParameterThreadLocal.getBorrowVersion();
        Integer appVersion = ParameterThreadLocal.getIv();
        return routerExecutor.submit(() -> lendPlanOptimizationManage.callLendPlan(customerStrategyV4Req, requestChannel, borrowVersion, appVersion, System.currentTimeMillis()));
    }

    /**
     * 处理产品补件
     *
     * @param lendMatchV2Input 借款撮合参数
     * @param output           借款撮合返回信息
     */
    private void handleProductBlockSupplement(LendMatchV2Input lendMatchV2Input, LendMatchV2Output output) {

        // 获取产品补件项信息
        LendRiskBlockOutputForLendMatch productBlockSupplementForLendMatch = productBizBlockV4Service.doProductBlockSupplementForLendMatch(lendMatchV2Input);

        // 构建补件阻断信息
        LendRiskBlockOutputForLendMatch lendRiskBlockOutput = lendBizBlockService.mergeExcludeAndAssembleBlockOutput(Arrays.asList(productBlockSupplementForLendMatch, output.getLendRiskBlockOutput()));
        output.setLendRiskBlockOutput(lendRiskBlockOutput);

        // 打印埋点
        StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_lendRoute_barrier);
    }

    /**
     * 处理风险补件项
     *
     * @param lendMatchV2Input  借款撮合参数
     * @param lendRouteV4Config 借款路由配置信息
     * @param output            借款撮合返回信息
     * @return 风险补件项信息
     */
    private LendRiskBlockOutputForLendMatch handleLendRiskBlock(LendMatchV2Input lendMatchV2Input, LendRouteV4Config lendRouteV4Config, LendMatchV2Output output) {
        // 获取风险补件信息
        LendRiskBlockOutputForLendMatch lendRiskBlockOutput = riskBizBlockV4Service.riskBizBlockForLendMatchV2(lendMatchV2Input, lendRouteV4Config);

        // 组装风险补件项目
        LendMatchV2Builder.assembleForBusinessExecutionItem(lendRiskBlockOutput);
        output.setLendRiskBlockOutput(lendRiskBlockOutput);

        // 打印补件埋点信息
        LeLogMonitorLendRouteV4.riskBlockForLendMatchV2(lendRiskBlockOutput, lendMatchV2Input);

        // 保存补件信息到lendExecutionItem
        lendExecutionItemV4Repository.saveRiskExecutionItemForLendMatchV2(lendRiskBlockOutput, lendMatchV2Input);
        TraceMonitor.addStep(lendMatchV2Input.getTraceSerial(), TraceNodeConstants.REALRISK_BLOCK);
        return lendRiskBlockOutput;
    }

    /**
     * 获取额度信息
     *
     * @param lendMatchV2Input  借款撮合参数
     * @param lendRouteV4Config 借款路由配置信息
     * @return 用户额度信息
     */
    private UserLimitAccount getUserLimitAccount(LendMatchV2Input lendMatchV2Input, LendRouteV4Config lendRouteV4Config) {
        UserLimitAccount userLimitAccount;
        if (AssetTypeEnum.HEAVY.equals(lendMatchV2Input.getAssetType())) {
            checkUserLimitReview(lendMatchV2Input.getUid());
            userLimitAccount = loanMapService.heavyAccount(() -> fetchAndCheckUserLimit(lendMatchV2Input, lendRouteV4Config), lendMatchV2Input.getUid(), lendMatchV2Input.getBizSerial());
        } else {
            userLimitAccount = fetchAndCheckUserLimit(lendMatchV2Input, lendRouteV4Config);
        }
        return userLimitAccount;
    }


    /**
     * 处理轻资产试算路由
     *
     * @param lendMatchV2Input 试算入参
     * @param hasLightAccount   是否有轻资产额度账户
     */
    private LendRouteV3Resp handleLightRoute(LendMatchV2Input lendMatchV2Input, boolean hasLightAccount) {
        // 调用路由
        LightLendRouteReq lightLendRouteReq = buildLightLendRouteReq(lendMatchV2Input, hasLightAccount);
        return lendBizCacheOperation.clearAll(() -> lightLendRouteService.lendRoute(lightLendRouteReq));
    }

    private LightLendRouteReq buildLightLendRouteReq(LendMatchV2Input lendMatchV2Input, boolean hasLightAccount) {
        LightLendRouteReq lightLendRouteReq = new LightLendRouteReq();
        lightLendRouteReq.setBizSerial(lendMatchV2Input.getBizSerial());
        lightLendRouteReq.setAssetType(lendMatchV2Input.getAssetType().name());
        lightLendRouteReq.setUid(lendMatchV2Input.getUid());
        lightLendRouteReq.setBizType(lendMatchV2Input.getBizType().name());
        lightLendRouteReq.setLendSource(LendSourceService.transferToAlias(lendMatchV2Input.getLendSource()));
        lightLendRouteReq.setBank(lendMatchV2Input.getBank());
        lightLendRouteReq.setAssetId(lendMatchV2Input.getAssetId());
        lightLendRouteReq.setRejectLightPreLoan(lendMatchV2Input.getRejectLightPreLoan());
        lightLendRouteReq.setHasLightAccount(hasLightAccount);
        lightLendRouteReq.setTraceSerial(lendMatchV2Input.getTraceSerial());
        if (BooleanUtils.isNotTrue(lightLendRouteReq.getRejectLightPreLoan())) {
            lightLendRouteReq.setAllowPreLoan(1);
        }
        lightLendRouteReq.setExtInputField(lendMatchV2Input.getExtInputField());
        return lightLendRouteReq;
    }

    private CustomerStrategyV4Resp buildCustomerStrategyV4Resp(LendRouteV3Resp lendRouteV3Resp) {
        CustomerStrategyV4Resp customerStrategyV4Resp = new CustomerStrategyV4Resp();
        customerStrategyV4Resp.setResultStatus(CustomerStrategyV4Resp.ResultStatus.SUCCESS);
        customerStrategyV4Resp.setMinLend(lendRouteV3Resp.getMinLend());
        customerStrategyV4Resp.setMaxLend(lendRouteV3Resp.getMaxLend());
        return customerStrategyV4Resp;
    }

    /**
     * 使用默认借款方案异步执行路由
     * @param lendMatchV2Input  借款撮合参数
     * @param output    借款撮合返回信息
     */
    public void asyncDefaultUserPlanLendRoute(LendMatchV2Input lendMatchV2Input, LendMatchV2Output output) {
        try {
            if (!executeAsyncLendRoute(lendMatchV2Input)) {
                // 不需要执行直接返回
                return;
            }
            routerExecutor.submit(() -> {
                LendRouteV3Bo lendRouteV3Bo = buildLendRouteV3Bo(lendMatchV2Input, output);
                // 执行路由前先加锁
                String lockKey = LendRouteV3Utils.buildOrGetLockKey(lendRouteV3Bo);
                LendRouteV4Config.LendRoute lendRoute = configs.getLendRouteV4Config().getLendRoute();
                boolean b = distributedLock.tryLockV1(lockKey, lendRoute.getCacheLockLeaseTimeMills(), lendRoute.getCacheLockLeaseTimeMills());
                if (b) {
                    try {
                        // 加锁成功后执行借款路由
                        lendRouteV3Service.lendRoute(lendRouteV3Bo);
                    } finally {
                        // 执行完成后解锁
                        distributedLock.unlock(lockKey);
                    }
                } else {
                    log.warn("异步路由获取锁失败，不执行异步路由，bizSerial:{}", lendRouteV3Bo.getBizSerial());
                }
            });
        } catch (RejectedExecutionException e) {
            // 异步路由提交时被拒绝，打印 warn 日志，不影响主路由流程，不需要做异常处理
            LELog.warn(log, e, () -> LogPayLoad.of("「默认借款方案异步执行丘比特路由」 提交执行被拒绝", e));
        } catch (Exception e) {
            // 异步路由执行时异常，打印 warn 日志，不影响主路由流程，不需要做异常处理
            LELog.warn(log, e, () -> LogPayLoad.of("「默认借款方案异步执行丘比特路由」 执行时异常", e));
        }
    }

    /**
     * 判断是否触发异步路由
     * @param lendMatchV2Input  借款撮合参数
     * @return  true: 触发异步路由
     */
    private boolean executeAsyncLendRoute(LendMatchV2Input lendMatchV2Input) {
        // 轻重预借款、轻资产不触发
        if (LendTypeCode.isPreLoan(lendMatchV2Input.getLendType())
                || LendTypeCode.isLightPreLoan(lendMatchV2Input.getLendType())
                || lendMatchV2Input.getAssetType() == AssetTypeEnum.LIGHT) {
            return false;
        }
        // 灰度判断，不在灰度内时直接返回，不触发异步路由
        return LEGraySwitchUtil.isSwitchOn(
                LEFunSwitchCode.LEND_ROUTE_ASYNC_SWITCH,
                lendMatchV2Input.getUid(),
                configs.getFunGraySwitchNew());
    }

    /**
     * 构建异步路由业务bo
     * @param lendMatchV2Input  借款撮合参数
     * @param output    借款撮合返回信息
     * @return  LendRouteV3Bo
     */
    private LendRouteV3Bo buildLendRouteV3Bo(LendMatchV2Input lendMatchV2Input, LendMatchV2Output output) {
        // 加载权益配置
        EquityConf equityConf = equityService.getHeavyEquityConf(lendMatchV2Input.getBizSerial(), lendMatchV2Input.getUid(), FEE_PACKAGE_PRODUCT_CLASS);
        LendRouteV3Req req = LendMatchV2Builder.buildLendRouteV3Req(lendMatchV2Input, output);
        // 异步路由
        LendRouteV3Bo lendRouteV3Bo = lendRouteV3Service.transReqToBo(req);
        lendRouteV3Bo.setAsyncRoute(true);
        // 支持权益
        boolean supportEquity = equityConf != null ? equityConf.getIsOpen() : false;
        lendRouteV3Bo.setSupportEquity(supportEquity);
        if (supportEquity) {
            // 是否默认使用权益
            lendRouteV3Bo.setHasUsedEquity(equityService.firstLendRouteUsedEquity(lendMatchV2Input.getUid()));
        }
        return lendRouteV3Bo;
    }

    private UserLimitAccount fetchAndCheckUserLimit(LendMatchV2Input lendMatchV2Req, LendRouteV4Config lendRouteV4Config) {
        StepBarrierTracker.stepNode(LendFirstNodeCode.lendengine_lendMatch_queryLimit_barrier);
        UserLimitAccount userLimitAccount;
        try {
            userLimitAccount = lendBizCacheProxyService.safetyUserLimitAccount(lendMatchV2Req.getBizSerial(), UserAccountGatherReq.builder()
                    .uid(lendMatchV2Req.getUid())
                    .accountType(lendMatchV2Req.getAccountType())
                    .userAccType(lendMatchV2Req.getUserAccType())
                    .productCd(lendMatchV2Req.getProductCd())
                    .lendSource(lendMatchV2Req.getLendSource())
                    .customerLimitSupport(lendMatchV2Req.getCustomerLimitSupport())
                    .bizType(lendMatchV2Req.getBizType())
                    .build(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE_WITHOUT_CACHE);
            StepBarrierTracker.addField("availableLimit", userLimitAccount.getAvailableLimit());
        } catch (CjjException e) {
            if (ErrorRspCode.ACCOUNT_NOT_EXISTS.getCode() == e.getCode()) {
                if (AssetTypeEnum.LIGHT.equals(lendMatchV2Req.getAssetType())) {
                    return null;
                }
                throw LendExceptionUtils.newClientException(ErrorCode.QUERY_ACCOUNT_LIMIT_ERROR);
            } else {
                throw e;
            }
        }
        LendRouteV4Config.CustomerStrategy customerStrategy = lendRouteV4Config.fetchCustomerStrategy();
        // REQ-22208 重资产无差别删除 900004 逻辑
        if (null != lendMatchV2Req.getAssetType()
                && AssetTypeEnum.LIGHT.equals(lendMatchV2Req.getAssetType()) && switchConfigService.lendMatchLimitSwitch(SwitchConfigService.LIMIT_LESS_500, lendMatchV2Req.getUid())) {
            return userLimitAccount;
        } else {
            if (null != lendMatchV2Req.getAssetType()
                    && AssetTypeEnum.LIGHT.equals(lendMatchV2Req.getAssetType())
                    && !customerStrategy.checkMinLendAmount(userLimitAccount.getAvailableLimit())) {
                trackingService.trackingLendMatchCommonRecord(lendMatchV2Req, LeBizActionCode.TRADE_LEND_FIRST_LIMIT);
                throw LendExceptionUtils.newClientException(ErrorCode.USER_AVAILABLE_NOT_ENOUGH);
            }
        }
        return userLimitAccount;
    }

    private void assembleLendMatchV2Input(LendMatchV2Input lendMatchV2Req) {
        TraceLogData.setExtensionPoint("version", lendMatchV2Req.getVersion());
        TraceLogData.setExtensionPoint("assetType", lendMatchV2Req.getAssetType());
        lendMatchV2Req.setUserAccType(LEUtils.convertAssetTypeToUserAccType(lendMatchV2Req.getAssetType()));
        if (lendMatchV2Req.getAssetType() == AssetTypeEnum.LIGHT) {
            lendMatchV2Req.setAccountType(LightUtils.calAccountType(lendMatchV2Req.getBizType()));
        } else {
            Args.notNull(lendMatchV2Req.getBizType(), "bizType");
            lendMatchV2Req.setProductCd(BizTypeToProductCdConverter.calcProductCd(lendMatchV2Req.getProductCd(), lendMatchV2Req.getBizType(),
                    null, lendMatchV2Req.getBizTypeTag(), LendSourceService.transferToAlias(lendMatchV2Req.getLendSource())));
            lendMatchV2Req.setAccountType(productConfigProvider.safetyAccountType(lendMatchV2Req.getProductCd()));
        }
    }

    /**
     * 通过魔方查询用户借款撮合额度重审结果。
     *
     * @param uid 用户ID
     * @return 如果查询结果为真，则返回true；否则返回false。
     */
    private boolean searchLimitReviewResultByMagic(String uid) {
        try {
            Map<String, String> config = configs.getLimitReviewMagicConfig();
            String keyA = config.get(MAGIC_QUERY_LIMIT_REVIEW_KEY_A);
            String keyB = config.get(MAGIC_QUERY_LIMIT_REVIEW_KEY_B);
            Map<String, Object> params = Maps.newHashMap();
            params.put(MAGIC_QUERY_UID_KEY, uid);
            boolean magicResultA = doMagicForMatch(uid, keyA, params, Integer.valueOf(config.get(MAGIC_QUERY_TIME_OUT)));
            if (!magicResultA) {
                return doMagicForMatch(uid, keyB, params, Integer.valueOf(config.get(MAGIC_QUERY_TIME_OUT)));
            }
            return true;
        } catch (Exception e) {
            LELog.warn(log, e, () -> "借款撮合额度重审调用魔方发生异常");
        }
        return false;
    }

    /**
     * 执行魔方
     *
     * @param uid    用户唯一标识符。
     * @param key    需要查询的键。
     * @param params 查询参数。
     * @param time   时间戳，用于查询时的参数。
     * @return 如果魔方查询返回真值，则返回true；否则返回false。
     */
    private boolean doMagicForMatch(String uid, String key, Map<String, Object> params, Integer time) {
        if (StringUtils.isEmpty(key)) {
            return false;
        }
        // 特征获取
        return BooleanUtils.isTrue(featureQueryServiceDelegator.getFeatureValue(uid, key, params));
    }


    /**
     * 检查用户是否超出额度审查限制。
     * 如果用户超出限制，则抛出一个客户端异常。
     *
     * @param uid 用户的唯一标识符。
     * @throws LendExceptionUtils 如果用户超出额度审查限制，抛出客户端异常。
     */
    private void checkUserLimitReview(String uid) {
        // REQ-26756:借款路由失败专项-第一步添加额度重审判断
        if (1 == configs.getLimitReviewSwitchConfig()
                && searchLimitReviewResultByMagic(uid)) {
            throw LendExceptionUtils.newClientException(ErrorCode.LIMIT_ACCOUNT_REVIEW_ERROR);
        }
    }

}
