package cn.caijiajia.lendengine.service.lend.v3;


import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.lendengine.common.bo.*;
import cn.caijiajia.lendengine.common.constant.*;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.impl.LendBizFlowClientImpl;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionCommonLendRoutePerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.resolver.input.BizDecisionBankRouteInputActualAnnualFeeRateResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogOption;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.LeBizTypeTagUtils;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.repayengine.common.constant.BizTypeTag;
import cn.caijiajia.tradecommon.logmonitor.service.TraceMonitor;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class LendRouteV3Service {

    public static final String LEND_ROUTE_BIZ_KEY = "lendRouteBizKey";
    public static final String LEND_ROUTE_PRE_LEND = "lendRoutePreLend";
    public static final String LEND_ROUTE_BIZ_SERIAL = "lendRouteBizSerial";
    public static final String BIZ_SERIAL_NO = "bizSerialNo";
    public static final String SCENE = "scene";
    Logger logger = LoggerFactory.getLogger(LendRouteV3Service.class);
    @Autowired
    LendengineFunctions lendengineFunctions;

    @Autowired
    Configs configs;

    @Autowired
    SyncOssService syncOssService;

    @Autowired
    private BizDecisionCommonLendRoutePerformer commonLendRoutePerformer;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Autowired
    private ILendBizCacheOperation lendBizCacheOperation;

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private LendBizFlowClientImpl lendBizFlowClient;

    @Autowired
    private BizDecisionBankRouteInputActualAnnualFeeRateResolver actualAnnualFeeRateResolver;

    /**
     * 根据会议结论，需要在lendengine实现前端展示的优化：
     * 1. 用户选择的还款方式或分期与最终决策出的还款方式或分期不同时，不满足最终决策出的还款方式或分期置灰
     * 2. 实现上入参还款方式或分期与响应默认还款方式或分期不一致时，将入参还款方式或分期enabled字段设为false
     */
    @VisibleForTesting
    static void doArrangeResp(LendRouteV3Req req, LendRouteV3Resp resp) {
        if (CollectionUtils.isEmpty(resp.getRepayTypList())) {
            return;
        }
        if (reqIllegal(req)) {
            return;
        }
        if (repayTypeRespIllegal(req, resp.getRepayTypList())) {
            return;
        }
        RepayTypeBoV3 repayType = arrangeAndGetDefaultRepayType(req, req.getRepayType(), resp.getRepayTypList());
        arrangeStage(req, req.getStage(), repayType);

        if (outerStageIllegal(req, resp.getStageList())) {
            return;
        }
        arrangeOuterStage(req, req.getStage(), resp.getStageList());
    }

    private static boolean outerStageIllegal(LendRouteV3Req req, List<StageBoV3> stageList) {
        if (CollectionUtils.isEmpty(stageList)) {
            return true;
        }
        if (stageList.stream()
                .noneMatch(stageBoV3 -> stageBoV3.isDefaultStage() && stageBoV3.isEnable())) {
            LELog.warn(log, null, () -> LogPayLoad.of("「丘比特路由响应页面优化」 无可用的分期", stageList, req.getLendType()));
            return true;
        }
        return false;
    }

    private static void arrangeOuterStage(LendRouteV3Req req, Integer stageInput, List<StageBoV3> stageList) {
        StageBoV3 stageBoV3 = stageList.stream().filter(StageBoV3::isDefaultStage).findAny().orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.LEND_ROUTE_ENTRANCE_ARRANGE_BUG));
        if (!stageInput.equals(stageBoV3.getStage())) {
            stageList.stream().filter(stage -> stageInput.equals(stage.getStage()))
                    .forEach(stage -> {
                        stage.setEnable(false);
                        LELog.warn(log, null, () -> LogPayLoad.of("「丘比特路由响应页面优化已修正」 分期", stageInput, stageList, req.getLendType()));
                    });
        }
    }

    private static RepayTypeBoV3 arrangeAndGetDefaultRepayType(LendRouteV3Req req, String repayTypeInput, List<RepayTypeBoV3> repayTypList) {
        RepayTypeBoV3 repayTypeOutput = repayTypList.stream().filter(RepayTypeBoV3::isDefaultRepay).findAny().orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.LEND_ROUTE_ENTRANCE_ARRANGE_BUG));
        if (!StringUtils.equals(repayTypeInput, repayTypeOutput.getRepayTypCode())) {
            repayTypList.stream().filter(repayType -> StringUtils.equals(repayTypeInput, repayType.getRepayTypCode()))
                    .forEach(repayType -> {
                        repayType.setEnable(false);
                        LELog.warn(log, null, () -> LogPayLoad.of("「丘比特路由响应页面优化已修正」 还款方式", repayTypeInput, repayTypList, req.getLendType()));
                    });
        }
        return repayTypeOutput;
    }

    private static void arrangeStage(LendRouteV3Req req, Integer stageInput, RepayTypeBoV3 repayType) {
        StageBoV3 stageBoV3 = repayType.getStageBoV3List().stream().filter(StageBoV3::isDefaultStage).findAny().orElseThrow(() -> ExceptionUtils.newClientException(ErrorRspCode.LEND_ROUTE_ENTRANCE_ARRANGE_BUG));
        if (!stageInput.equals(stageBoV3.getStage())) {
            repayType.getStageBoV3List().stream().filter(stage -> stageInput.equals(stage.getStage()))
                    .forEach(stage -> {
                        stage.setEnable(false);
                        LELog.warn(log, null, () -> LogPayLoad.of("「丘比特路由响应页面优化已修正」 分期", stageInput, repayType, req.getLendType()));
                    });
        }
    }

    private static boolean reqIllegal(LendRouteV3Req req) {
        return StringUtils.isBlank(req.getRepayType()) || req.getStage() == null;
    }

    /**
     * 响应非法
     */
    private static boolean repayTypeRespIllegal(LendRouteV3Req req, List<RepayTypeBoV3> repayTypList) {
        List<RepayTypeBoV3> repayTypeBoV3s = repayTypList.stream()
                .filter(repayType -> repayType.isDefaultRepay() && repayType.isEnable())
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(repayTypeBoV3s)) {
            LELog.warn(log, null, () -> LogPayLoad.of("「丘比特路由响应页面优化」 无可用的还款方式", repayTypList, req.getLendType()));
            return true;
        }
        if (repayTypeBoV3s.stream().map(RepayTypeBoV3::getStageBoV3List)
                .filter(CollectionUtils::isNotEmpty)
                .flatMap(Collection::stream)
                .noneMatch(stageBoV3 -> stageBoV3.isDefaultStage() && stageBoV3.isEnable())) {
            LELog.warn(log, null, () -> LogPayLoad.of("「丘比特路由响应页面优化」 无可用的分期", repayTypeBoV3s, req.getLendType()));
            return true;
        }
        return false;
    }

    public LendRouteV3Resp lendRoute(LendRouteV3Req req) {
        // 计算productCd放在客群流程
        calcProductCd(req);
        LendRouteV3Resp resp = lendRoute(transReqToBo(req));
        arrangeResp(req, resp);
        return resp;
    }

    public LendRouteV3Resp lendRoute(LendRouteV3Bo bo) {
        return lendBizCacheOperation.clearAll(() -> doLendRoute(bo));
    }

    @SuppressWarnings("unchecked")
    private LendRouteV3Resp doLendRoute(LendRouteV3Bo bo) {
        // 初始化facts
        if (bo.getLeReqFacts() == null) {
            bo.setLeReqFacts(new HashMap<>());
        }
        bo.getLeReqFacts().putAll(commonLendRoutePerformer.fetchReqFacts(bo, Lists.newArrayList(
                BizDecisionBankRouteElementEnum.CHANNEL,
                BizDecisionBankRouteElementEnum.ACTUAL_ANNUAL_FEE_RATE
        )));
        arrangeLendRouteV3Bo(bo);
        LendRouteContextV3 context = initContext(bo);
        Map<String, Object> facts = Maps.newHashMap();
        try {
            BizflowResp<LendRouteContextV3> resp = buildBizReqAndRunBizFlow(context);
            facts = MapUtils.isNotEmpty((resp.getFacts())) ? resp.getFacts() : Maps.newHashMap();

            // 保存路由结果到缓存，用于下次路由时基于上次结果进行试算
            saveLendRouteResultToCache(context, bo);

            // 如果结果为不成功，有重资产策略路由结果为空标识，并且需要走轻资产兜底路由，则走一遍轻资产兜底路由流程
            if (isNotSuccess(resp) && LendRouteV3Utils.haveHeavyStEmptyTag(facts) && doLightRouteBottom(context)) {
                resp = flowTraceProxyUtil.getBean(this.getClass()).getLightBottomBizflowResp(context, facts);
                facts = MapUtils.isNotEmpty((resp.getFacts())) ? resp.getFacts() : Maps.newHashMap();
                if (null != context.getLendRouteV3Resp() && Boolean.FALSE.equals(context.getLendRouteV3Resp().isHeavyToLight())) {
                    loanMapService.heavyToLightQuit(bo.getUid(), bo.getLendApplyBizSerial());
                }
            }
            if (isNotSuccess(resp)) {
                return respFail(context, resp.getMessage());
            }
            return respSuccess(context, context.getLendRouteV3Resp());
        } catch (Exception e) {
            logger.warn("准入丘比特调用异常!", e);
            return respFail(context, e.getMessage());
        } finally {
            logRoute(context, facts);
            TraceMonitor.setExtensionPoint(bo.getTraceSerial(), "assetType", AssetTypeEnum.HEAVY.name());
            TraceMonitor.setExtensionPoint(bo.getTraceSerial(), "haveParam", LendRouteWayEnum.OUT_AD.name().equals(bo.getLendRouteWay().name()) ? "false" : "true");
        }
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_HEAVY_TO_LIGHT_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public BizflowResp<LendRouteContextV3> getLightBottomBizflowResp(@FlowNodeBizData(type = ContextBizDataType.PROXY) LendRouteContextV3 context, Map<String, Object> facts) {
        BizFlowReq<LendRouteContextV3> bizFlowReq = buildLightRouteBottomBizReq(context, facts);
        // bizflow key 转换为 bizflow 1.5 的 key
        bizFlowReq.setBizKey(configs.getLendProcessBizFlow().get(bizFlowReq.getBizKey()));
        bizFlowReq.setIgnoreNextHandleTime(true);
        FlowTraceContextThreadLocal.addBizData(LendEngineServiceMapConstant.BIZ_FLOW_BIZ_SERIAL, bizFlowReq.getBizSerial());
        return lendBizFlowClient.runStatelessBizFlow(bizFlowReq);
    }

    private void logRoute(LendRouteContextV3 context, Map<String, Object> facts) {
        processLogEngOutKey(context, facts);
        //通过logMonitor上传到数仓
        try {
            logMonitor(context, facts);
        } catch (Throwable e) {
            LELog.warn(logger, e, () -> LogPayLoad.of("路由日志输出到logMonitor出错", facts));
        }

    }

    private void arrangeResp(LendRouteV3Req req, LendRouteV3Resp resp) {
        LEUtils.suppressException(() -> doArrangeResp(req, resp), "「丘比特路由响应页面优化」 路由响应处理发生未知原因异常");
    }

    private void logMonitor(LendRouteContextV3 context, Map<String, Object> facts) {
        Map<String, Object> logMap = new LinkedHashMap<>();
        logMap.put("uid", context.getLendRouteBoV3().getUid());
        logMap.put("lendRouteWay", context.getLendRouteBoV3().getLendRouteWay().name());
        logMap.put("bizType", context.getLendRouteBoV3().getBizType());
        logMap.put("logTime", new Date());
        logMap.put("bizSerial", context.getLendRouteBoV3().getBizSerial());
        logMap.put("traceId", MDC.get("traceId"));

        LendRouteCacheBo lendRouteCacheBo = context.fetchLendRouteCacheBo();
        logMap.put("headCacheStatus", lendRouteCacheBo.getHeadCacheStatus());
        logMap.put("headCacheDesc", lendRouteCacheBo.getHeadCacheDesc());
        logMap.put("headCacheDateTime", lendRouteCacheBo.getHeadDateTime());
        logMap.put("tailCacheStatus", lendRouteCacheBo.getTailCacheStatus());
        logMap.put("tailSaveDesc", lendRouteCacheBo.getTailSaveDesc());
        logMap.put("cacheKey", lendRouteCacheBo.getCacheKey());

        logMap.put("annualFeeRate", calcValue(facts, BizDecisionBankRouteElementEnum.ACTUAL_ANNUAL_FEE_RATE.getKey(), LendRouteInputKeyV3Service.InputKey.ANNUAL_FEE_RATE));
        logMap.put("stage", context.getLendRouteBoV3().getStage());
        logMap.put("lendAmount", context.getLendRouteBoV3().getLendAmount());
        logMap.put("repayType", context.getLendRouteBoV3().getRepayType());

        // 电销渠道逻辑纠正
        logMap.put("lendSource", getLendSource(context));
        //1资方基础池
        logMap.put("processSourceTc", TradeUtils.toStr(context.getFundInfoV3().getProcessSourceTc()));
        //2头寸资方池
        logMap.put("processAfterTc", TradeUtils.toStr(context.getFundInfoV3().getProcessAfterTc()));
        //3-->准入前置过滤日志
        logMap.put("preAdFilterLog", calcPreAdFilterLogForLogMonitor(context.getFundInfoV3().getFrontAdmissionLogMap()));
        //3准入调SP池
        logMap.put("fundSPAdmissionInList", Optional.ofNullable(((List) facts.get(BizFlowConstants.FACTS_ADMISSION_LIST)))
                .map(list -> list.stream().map(m -> ((Map) m).get("assetIdList")).flatMap(l -> ((List) l).stream()).collect(Collectors.joining(","))).orElse(null));
        //4准入SP输出池
        logMap.put("fundSPAdmissionOutList", TradeUtils.toStr(context.getFundInfoV3().getProcessAfterAdmissionOutput()));
        //5准入基础池
        logMap.put("processAfterAdmission", TradeUtils.toStr(context.getFundInfoV3().getProcessAfterAdmission()));
        //4-->策略前置过滤
        logMap.put("preStFilterLog", calcPreStFilterLogForLogMonitor(context.getFundInfoV3().getFilterLogicLog()));
        //6资方策略池
        logMap.put("fundStrategyList", TradeUtils.nvl(TradeUtils.toStr(context.getFundInfoV3().getProcessHitList()), "empty"));
        logMap.put("sortableFundsList", TradeUtils.nvl(TradeUtils.toStr(context.getFundInfoV3().getSortableFundAssetIds()), "empty"));
        //6.1暂无头寸资金列表（列表2 = 月度排期资金包 − 头寸通过资金包）
        logMap.put("noPositionFunds", TradeUtils.nvl(TradeUtils.toStr(context.getFundInfoV3().getNoPositionFundAssetIds()), "empty"));
        logMap.put("routableFundsList", TradeUtils.nvl(TradeUtils.toStr(context.getFundInfoV3().getRoutableFundAssetIds()), "empty"));
        //7路由结果
        logMap.put("routeResult", context.getFundInfoV3().getBank() + "-" + context.getFundInfoV3().getAssetId());
        // 8路由信息
        logMap.put("routeResultType", LendRouteV3Utils.getHeavyRouteResultType(context));
        logMap.put("routeMsg", context.getLendRouteV3Resp().getRespMsg());
        logMap.put(LEND_ROUTE_BIZ_KEY, facts.get(LEND_ROUTE_BIZ_KEY));
        // 9异步路由
        logMap.put("asyncRoute", BooleanUtils.isTrue(context.getLendRouteBoV3().getAsyncRoute()));

        MetricsLogger.logJson("lend_router_log_v3", logMap);

    }

    /**
     * 获取借贷来源
     * 本方法旨在确定借贷操作的来源渠道，主要基于请求渠道和上下文信息进行判断
     *
     * @param context 借贷路由上下文对象，包含借贷操作的相关信息
     * @return 借贷操作的来源渠道字符串
     */
    private String getLendSource(LendRouteContextV3 context) {
        // 电销渠道逻辑纠正
        String requestChannel = ParameterThreadLocal.getRequestChannel();
        // 如果请求渠道非空且为"echo"，则直接返回"echo"作为借贷来源
        if (StringUtils.isNotBlank(requestChannel) && "echo".equals(requestChannel)) {
            return requestChannel;
        } else {
            // 否则，从上下文对象中获取借贷来源
            return context.getLendRouteBoV3().getLendSource();
        }
    }


    private Object calcPreAdFilterLogForLogMonitor(LinkedHashMap<String, List<String>> frontAdmissionLogMap) {
        if (MapUtils.isEmpty(frontAdmissionLogMap)) {
            return "empty";
        }
        return frontAdmissionLogMap.keySet();
    }

    private Object calcPreStFilterLogForLogMonitor(LinkedHashMap<String, LinkedHashMap<String, Object>> filterLogicLogMap) {
        if (MapUtils.isEmpty(filterLogicLogMap)) {
            return "empty";
        }
        return filterLogicLogMap.values().stream()
                .flatMap(i -> i.values().stream())
                .map(this::calcStFilterLogDesc)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
    }

    private List<String> calcStFilterLogDesc(Object obj) {
        if (obj == null) {
            return Lists.newArrayList("empty");
        }
        if (obj instanceof Map) {
            return ((Map<?, ?>) obj).keySet().stream().map(String::valueOf).collect(Collectors.toList());
        }
        return Lists.newArrayList(obj.toString());
    }

    private Object calcValue(Map<String, Object> facts, String... keyArr) {
        Object value = null;
        for (String key : keyArr) {
            value = facts.get(key);
            if (value != null) {
                return value;
            }
        }
        return value;
    }

    private LendRouteContextV3 initContext(LendRouteV3Bo bo) {
        LendRouteContextV3 context = new LendRouteContextV3();
        context.setLendRouteBoV3(bo);
        return context;
    }


    private boolean isNotSuccess(BizflowResp<LendRouteContextV3> resp) {
        return !BizFlowStatus.SUCCESS.equals(resp.getResult());
    }

    private void processLogEngOutKey(LendRouteContextV3 context, Map<String, Object> facts) {
        LinkedHashMap<String, Object> logMap = new LinkedHashMap<>();
        logMap.put("tag", "v3RouteContextComplex");
        logMap.put("v3RouteContext", context.getLendRouteBoV3());
        FundInfoV3 fundInfo = context.getFundInfoV3();
        CustomerStrategyBoV3 customerStrategy = context.getCustomerStrategyV3Bo();
        LendRouteV3Bo lendRouteV3Bo = context.getLendRouteBoV3();
        //调用来源
        logMap.put("lendRouteWay", lendRouteV3Bo.getLendRouteWay().name());
        logMap.put("language", "ENG");
        logMap.put("facts", facts);

        // 缓存信息
        LendRouteCacheBo lendRouteCacheBo = context.fetchLendRouteCacheBo();
        logMap.put("headCacheStatus", lendRouteCacheBo.getHeadCacheStatus());
        logMap.put("headCacheDesc", lendRouteCacheBo.getHeadCacheDesc());
        logMap.put("headCacheDateTime", lendRouteCacheBo.getHeadDateTime());
        logMap.put("tailCacheStatus", lendRouteCacheBo.getTailCacheStatus());
        logMap.put("tailSaveDesc", lendRouteCacheBo.getTailSaveDesc());
        logMap.put("cacheKey", lendRouteCacheBo.getCacheKey());

        //轮询过滤资方
        logMap.put("excludePollBank", lendRouteV3Bo.getExcludePollBank());

        //logMap.put("资方配置策略", fundInfo.getAssetLendRuleMap());
        //资方配置原始头寸
        logMap.put("tcPlan", new HashMap<>(fundInfo.getTcWeNaAssetMap()));
        //mysql头寸取值
        logMap.put("usedTc", fundInfo.getTcAssetIdLeMap());
        //当前选中的头寸
        logMap.put("hitTc", fundInfo.getProcessAfterTc());
        //资方下限
        logMap.put("fundMin", fundInfo.getAssetMinLendLimit());
        //资方上限
        logMap.put("fundMax", fundInfo.getAssetMaxLendLimit());

        //bu排序策略key
        logMap.put("buStrategyKey", customerStrategy.getStrategyKey());
        //策略下限
        logMap.put("strategyMin", customerStrategy.getMinLendAmount());
        //策略上线
        logMap.put("strategyMax", customerStrategy.getMaxLendAmount());
        //策略原始返回
        logMap.put("strategyResp", customerStrategy.getSourceLoanPlanResp());
        //策略推荐额度
        logMap.put("strategyAvailableLimit", customerStrategy.getSourceAvailableLimit());
        //策略推荐方案
        logMap.put("strategyPlan", customerStrategy.getSourceRepaymentMethodRespList());
        //
        logMap.put("aiSparking", fundInfo.getSparkEntityMap());
        logMap.put("aiVmDetail", fundInfo.getAiVmDetail());
        //1-->配置选资方池
        logMap.put("sourceFunds", fundInfo.getProcessSourceTc());
        //2-->头寸资方池
        logMap.put("tcFunds", fundInfo.getProcessAfterTc());
        //3-->准入前置过滤日志
        logMap.put("preAdFilterLog", fundInfo.getFrontAdmissionLogMap());
        //3-->准入资方池
        logMap.put("adFunds", fundInfo.getProcessAfterAdmission());
        //4-->策略前置过滤
        logMap.put("preStFilterLog", fundInfo.getFilterLogicLog());
        //4->降级列表
        logMap.put("downGradeList", fundInfo.getDownGradeHitList());
        //4->降级匹配
        logMap.put("downGradeHit", fundInfo.getDownGradeFlagMap());
        //5-->策略key
        logMap.put("hitKey", StringUtils.isEmpty(fundInfo.getHitKey()) ? String.valueOf(fundInfo.getRepayTyeCode())
                .concat("-").concat(String.valueOf(fundInfo.getStage())) : fundInfo.getHitKey());
        //5->策略资方池
        logMap.put("stFunds", fundInfo.getProcessHitList());
        logMap.put("sortableFunds", fundInfo.getSortableFundAssetIds());
        logMap.put("noPositionFunds", TradeUtils.nvl(TradeUtils.toStr(context.getFundInfoV3().getNoPositionFundAssetIds()), "empty"));
        logMap.put("routableFunds", fundInfo.getRoutableFundAssetIds());
        //6->路由结果
        logMap.put("v3RouteResult", fundInfo.getBank() + "-" + fundInfo.getAssetId());
        logMap.put("canUseEquity", fundInfo.getCanUseEquity());
        // 7->标签
        logMap.put("fundTags", fundInfo.getFundModeSplResultBo());
        if (!EnvUtil.isProd()) {
            LELog.info(log, null, () -> logMap, LogOption.of(SerializerFeature.WriteMapNullValue));
        } else {
            LELog.debug(log, null, () -> logMap, LogOption.of(SerializerFeature.WriteMapNullValue));
        }
        LELog.debug(log, context::getInvokeSeq);
        printLendRouteContextSimplify(logMap);
        //异步上传oss并入表上传记录
        syncOssService.syncInsertAndUploadOss(context, logMap, facts);
    }

    private void printLendRouteContextSimplify(LinkedHashMap<String, Object> logMap) {
        LinkedHashMap<String, Object> res = new LinkedHashMap<>();
        res.put("tag", "v3RouteContextSimplify");
        mapCopy(logMap, res, "v3RouteContext");

        // 缓存信息
        mapCopy(logMap, res, "headCacheStatus");
        mapCopy(logMap, res, "headCacheDesc");
        mapCopy(logMap, res, "tailCacheStatus");
        mapCopy(logMap, res, "tailSaveDesc");
        mapCopy(logMap, res, "headCacheDateTime");
        mapCopy(logMap, res, "cacheKey");

        mapCopy(logMap, res, "sourceFunds");
        mapCopy(logMap, res, "tcFunds");
        mapCopy(logMap, res, "preAdFilterLog");
        mapCopy(logMap, res, "adFunds");
        mapCopy(logMap, res, "preStFilterLog");
        mapCopy(logMap, res, "downGradeList");
        mapCopy(logMap, res, "downGradeHit");
        mapCopy(logMap, res, "hitKey");
        mapCopy(logMap, res, "stFunds");
        mapCopy(logMap, res, "sortableFunds");
        mapCopy(logMap, res, "noPositionFunds");
        mapCopy(logMap, res, "routableFunds");
        mapCopy(logMap, res, "fundTags");
        mapCopy(logMap, res, "v3RouteResult");
        LELog.info(log, null, () -> res, LogOption.of(SerializerFeature.WriteMapNullValue));
    }

    private void mapCopy(Map<String, Object> src, Map<String, Object> dist, String key) {
        Object val = src.get(key);
        if (val != null) {
            dist.put(key, val);
        }
    }


    public LendRouteV3Bo transReqToBo(LendRouteV3Req lendRouteV3Req) {
        LendRouteV3Bo lendRouteV3Bo = LendRouteV3Utils.transReqToBo(lendRouteV3Req);
        // 判断是否在灰度内，并对其lendSource做转换
        lendRouteV3Bo.setLendSource(lendRouteV3Bo.getLendSource());
        String realBizType = lendengineFunctions.calcActualAccType(lendRouteV3Bo.getUid(),
                lendRouteV3Bo.getBizType(), lendRouteV3Bo.getBank(), lendRouteV3Bo.getAssetId());
        lendRouteV3Bo.setBizType(realBizType);
        //对客额度需求
        lendRouteV3Bo.setCustomerLimitSupport(lendRouteV3Req.getCustomerLimitSupport());
        return lendRouteV3Bo;
    }

    private <T extends LendRouteContextV3> BizflowResp<T> buildBizReqAndRunBizFlow(T context) {
        BizFlowReq<T> executeReq = new BizFlowReq<>();
        // bizFlow key 转换为bizflow 1.5 的 key
        executeReq.setBizKey(configs.getLendProcessBizFlow().get(LendRouteV3Constants.MAIN_PROCESS_KEY));
        executeReq.setIgnoreNextHandleTime(true);
        // 调用方多次调用传入流水号可能不变，为了保证 bizFlow 流水号唯一，此处需要重新生成
        String leBizKey = UUID.randomUUID().toString();
        executeReq.setBizSerial(leBizKey);
        executeReq.setRequestParam(context);
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(LEND_ROUTE_BIZ_KEY, leBizKey);
        // 新增变量 bizSerialNo：lendRouteBizKey
        facts.put(BIZ_SERIAL_NO, leBizKey);
        facts.put(LEND_ROUTE_PRE_LEND, context.getLendRouteBoV3().getPreLendGray());
        facts.put(LEND_ROUTE_BIZ_SERIAL, context.getLendRouteBoV3().getBizSerial());
        // scene：loan
        facts.put(SCENE, "loan");
        executeReq.setFacts(facts);
        return lendBizFlowClient.runStatelessBizFlow(executeReq);
    }

    private <T extends LendRouteContextV3> BizFlowReq<T> buildLightRouteBottomBizReq(T context, Map<String, Object> mainFacts) {
        BizFlowReq<T> executeReq = new BizFlowReq<>();
        executeReq.setBizKey(LendRouteV3Constants.LIGHT_ROUTE_BOTTOM_PROCESS_KEY);
        // 调用方多次调用传入流水号可能不变，为了保证 bizFlow 流水号唯一，此处需要重新生成
        String leBizKey = UUID.randomUUID().toString();
        executeReq.setBizSerial(leBizKey);
        executeReq.setRequestParam(context);
        Map<String, Object> facts = Maps.newHashMap();
        facts.putAll(mainFacts);
        facts.put(LEND_ROUTE_BIZ_KEY, leBizKey);
        executeReq.setFacts(facts);
        return executeReq;
    }

    /**
     * 是否需要走轻资产兜底路由
     *
     * @param context
     * @return
     */
    private boolean doLightRouteBottom(LendRouteContextV3 context) {
        /**
         *          - 预借款
         * 			- API
         * 			- 轮询
         * 			- 非首次路由
         * 			- 极速借款
         */
        LendRouteV3Bo lendRouteBoV3 = context.getLendRouteBoV3();
        return !LeBizUtils.lendRoutePreLend(lendRouteBoV3)
                && !BizTypeCode.isApiAsset(lendRouteBoV3.getBizType())
                && LendRouteWayEnum.POLL != lendRouteBoV3.getLendRouteWay()
                && lendRouteBoV3.getFirstTimeRoute() != null && lendRouteBoV3.getFirstTimeRoute()
                && !LeBizTypeTagUtils.intersectionAny(lendRouteBoV3.getBizTypeTagCodeSet(),
                LeBizTypeTagUtils.NOT_SUPPORT_LIGHT_ROUTE_BOTTOM_FLOW_TAG).isPresent();
    }

    @SuppressWarnings("unchecked")
    private <T extends LendengineBaseResp> T respFail(LendRouteContextV3 context, String message) {
        LendRouteV3Resp resp = context.getLendRouteV3Resp();
        if (!ObjectUtils.isEmpty(resp)) {
            if (resp.getRespCode() == 0) {
                resp.setRespCode(500);
            }
            return (T) resp;
        }
        resp = new LendRouteV3Resp();
        resp.setRespCode(ErrorRspCode.LEND_AUDITING_ERROR.getCode());
        resp.setRespMsg(message);
        return (T) resp;
    }

    public <T extends LendengineBaseResp> T respSuccess(LendRouteContextV3 context, T resp) {
        resp.success();
        return resp;
    }

    private void arrangeLendRouteV3Bo(LendRouteV3Bo bo) {
        LEUtils.suppressException(() -> arrangeLendType(bo), "丘比特路由装配LendType时发生异常");
        bo.setPreLendGray(LendTypeCode.PRELOAN.name().equals(bo.getLendType()));
        bo.setBizTypeTagCodeSet(TradeUtils.nvl(bo.getBizTypeTagCodeSet(), new HashSet<>()));
    }

    private void arrangeLendType(LendRouteV3Bo bo) {
        if (StringUtils.isBlank(bo.getLendType())) {
            bo.setLendType(LendTypeCode.LOAN.name());
            return;
        }

        LendTypeCode lendType = EnumUtils.safetyConvert(LendTypeCode.class, bo.getLendType());
        bo.setLendType(lendType.name());
    }

    /**
     * 暂不兼容各种产品的提高版「{product}_SUPER」
     */
    private void calcProductCd(LendRouteV3Req req) {
        LEUtils.suppressException(() -> {
            String bizTypeTag = RepaymentEnum.isRepayAny(req.getRepayType()) ? BizTypeTag.REPAY_ANY
                    : RepaymentEnum.isFreeRepay(req.getRepayType()) ? BizTypeTagCode.FREE_REPAY.getTag() : null;
            BizTypeCode bizType = calcBizType(req);
            req.setProductCd(BizTypeToProductCdConverter.calcProductCd(req.getProductCd(), bizType, null, bizTypeTag, req.getLendSource()));
        }, "丘比特路由入参productCd计算发生异常");
    }

    private BizTypeCode calcBizType(LendRouteV3Req req) {
        if (StringUtils.isBlank(req.getBizType())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.ENUM_CONVERT_EXCEPTION, BizTypeCode.class.getSimpleName(), req.getBizType());
        }
        return EnumUtils.safetyConvert(BizTypeCode.class, req.getBizType());
    }

    /**
     * 保存路由结果到缓存
     * <p>
     * 在路由流程执行成功后，将路由结果（资金方和资金包信息）保存到Redis缓存中。
     * 该缓存用于下次路由时基于上次路由结果进行试算，以获得更准确的年化费率。
     *
     * <p>仅在以下条件同时满足时才会保存：
     * <ul>
     *     <li>context中的FundInfoV3不为空</li>
     *     <li>资金方(bank)不为空</li>
     *     <li>资金包ID(assetId)不为空</li>
     *     <li>用户uid不为空</li>
     *     <li>业务流水号(bizSerial)不为空</li>
     * </ul>
     *
     * @param context 路由上下文，包含路由结果信息
     * @param bo      路由业务对象，包含用户uid和业务流水号
     */
    private void saveLendRouteResultToCache(LendRouteContextV3 context, LendRouteV3Bo bo) {
        try {
            // 获取路由结果中的资金信息
            FundInfoV3 fundInfo = context.getFundInfoV3();
            if (fundInfo == null) {
                return;
            }

            String bank = fundInfo.getBank();
            String assetId = fundInfo.getAssetId();
            String uid = bo.getUid();
            String bizSerial = bo.getBizSerial();

            // 调用保存方法，内部会进行参数校验
            actualAnnualFeeRateResolver.saveLendRouteResult(uid, bizSerial, bank, assetId);
        } catch (Exception e) {
            // 静默失败：缓存保存失败不影响主流程
            LELog.warn(logger, e, () -> LogPayLoad.of("保存路由结果到缓存异常，不影响主流程", bo.getUid(), bo.getBizSerial()));
        }
    }

}
