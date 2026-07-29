package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.lendengine.common.bo.*;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionCommonLendRoutePerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lend.bo.DownGradeStFilterReq;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.IPreAdSupportService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.AssetIdFilterFunctions;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.service.tracking.TrackingService;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PreFundStV3Service extends BizFlowLendService implements IPreAdSupportService {

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private AssetIdFilterFunctions assetIdFilterFunctions;

    @Autowired
    private LendPropertyValidator validator;

    @Autowired
    private BizDecisionCommonLendRoutePerformer commonLendRoutePerformer;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Autowired
    private TrackingService trackingService;

    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public String getBizNodeName() {
        return "策略前置节点";
    }


    @Override
    @FlowOrder
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        if (LeBizUtils.lendRoutePreLend(context.getLendRouteBoV3())) {
            solveForPreLend(processContext, context);
            return createSuccessProcessResult();
        }

        if (!pLogic(processContext, context)) {
            do {
                flowTraceProxyUtil.getBean(this.getClass()).dLogic(processContext, context);
            }
            while (filterBankListForDownGrade(processContext, context));
        }
        // 打印策略前置节点执行结果埋点
        trackingService.trackingSTRecord(context, null, "preFundStResult", null, null, null, context.getFundInfoV3().getProcessHitList());
        return createSuccessProcessResult();
    }

    private void solveForPreLend(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        initFilterData(context);
        PeriodBo periodBo = new PeriodBo();
        periodBo.setPeriodCode(context.getLendRouteBoV3().getStage());

        RepaymentMethodBo repayType = new RepaymentMethodBo();
        String repayTypeCode = context.getLendRouteBoV3().getRepayType();
        repayType.setRepaymentMethodCode(repayTypeCode);
        // 预借款构建还款方式和productCd和对应关系
        String productCd = BizTypeToProductCdConverter.calcProductCd(context.getLendRouteBoV3().getProductCd(), EnumUtils.safetyConvert(BizTypeCode.class, context.getLendRouteBoV3().getBizType()), null, null);
        context.getLendRouteBoV3().fetchRepayTypeProductCdMap().put(repayTypeCode, productCd);
        if (filterLogic(context, periodBo, repayType)) {
            LendRouteV3Utils.setNeedStrategyAssetIdsToYiDun(processContext, context.getFundInfoV3().getProcessHitList());
            return;
        }
        logWarn(LendRouteV3Constants.LOG_MONITOR_ASSET_V3, ErrorRspCode.NO_HIT_SORT_PRE_LEND_LIST.getMsg(), context);
        BizFlowExceptionUtil.throwException(context, ErrorRspCode.NO_HIT_SORT_PRE_LEND_LIST);
    }

    private boolean pLogic(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        Map<String, Object> facts = processContext.getFacts();
        if (StringUtils.equals(String.valueOf(facts.get(LendRouteV3Constants.ST_PROCESS_FLAG)), LendRouteV3Constants.ST_PROCESS_D)) {
            if (MapUtils.isEmpty(context.getFundInfoV3().getDownGradeFlagMap()) || MapUtils.isEmpty(context.getFundInfoV3().getDownGradeHitList())) {
                candidateHitList(context);
            }
        } else {
            boolean flag = flowTraceProxyUtil.getBean(this.getClass()).stLogic(context);
            if (flag) {
                LendRouteV3Utils.setNeedStrategyAssetIdsToYiDun(processContext, context.getFundInfoV3().getProcessHitList());
                return true;
            }
            candidateHitList(context);
        }
        return false;
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_DOWNGRADING, contextSourceType = ContextSourceType.METHOD_PARAM)
    public void dLogic(ProcessContext<LendRouteContextV3> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendRouteContextV3 context) {
        Map<String, Boolean> dFlagMap = context.getFundInfoV3().getDownGradeFlagMap();
        Map<String, List<String>> dHitMap = context.getFundInfoV3().getDownGradeHitList();
        Map<String, Object> facts = processContext.getFacts();
        Optional<String> optKey = dFlagMap
                .keySet()
                .stream()
                .filter(dFlagMap::get)
                .findFirst();
        optKey.ifPresent(v -> {
            context.getFundInfoV3().setProcessHitList(dHitMap.get(v));
            String[] keys = Strings.split(v, '-');
            context.getFundInfoV3().setStage(Integer.valueOf(keys[2]));
            context.getFundInfoV3().setRepayTyeCode(keys[1]);
            context.getFundInfoV3().setHitKey(v);
            LendRouteV3Utils.setNeedStrategyAssetIdsToYiDun(processContext, context.getFundInfoV3().getProcessHitList());
            dFlagMap.put(optKey.get(), false);
        });

        if (optKey.isEmpty()) {
            facts.put(LendRouteV3Constants.ST_PROCESS_FLAG, LendRouteV3Constants.ST_PROCESS_F);
            logWarn(LendRouteV3Constants.LOG_MONITOR_ASSET_V3, ErrorRspCode.NO_HIT_SORT_LIST.getMsg(), context);
            // REQ-26756重资产借款路由匹配专项
            outOfRangeAmount(context);
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.NO_HIT_SORT_LIST);
        }

    }

    /**
     * 处理超出范围的金额
     *
     * @param context 路由上下文
     */
    private void outOfRangeAmount(LendRouteContextV3 context) {
        log.info("outOfRangeAmount:无可用资方匹配");
        Optional.ofNullable(context.getLendOutOfRangeBo())
                .filter(outOfRangeBo -> BooleanUtils.isTrue(outOfRangeBo.getOutOfRangeAmountFlag()))
                .ifPresent(outOfRangeBo -> {
                    context.getLendRouteV3Resp().setAvailableMaxLend(outOfRangeBo.getMaxAvailableAmount());
                    log.info("outOfRangeAmount:金额超出上下限");
                    BizFlowExceptionUtil.throwException(context, ErrorRspCode.LEND_AMOUNT_OUT_OF_RANGE_ERROR);
                });
    }

    /**
     * @return true: 无可用资方，重选营销方案；false：通过，继续流程
     */
    private boolean filterBankListForDownGrade(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        return LEUtils.suppressException(() -> {
            assembleInnerFacts(context);
            updateContextFacts(processContext, context);
            List<String> processHitList = context.getFundInfoV3().getProcessHitList();
            FundInfoV3 fundInfoV3 = context.getFundInfoV3();
            LinkedHashMap<String, Object> logMap = buildLogMap(context, fundInfoV3.getRepayTyeCode(), fundInfoV3.getStage(), BizFlowConstants.NARROW_WAY_DOWN_GRADE);
            DownGradeStFilterReq req = buildDownGradeStFilterReq(context);
            List<String> updatedProcessHitList = processHitList.stream()
                    .filter(bankAssetId -> !filterBankForDownGrade(context, bankAssetId, req, logMap))
                    .collect(Collectors.toList());
            context.getFundInfoV3().setProcessHitList(updatedProcessHitList);
            LendRouteV3Utils.setNeedStrategyAssetIdsToYiDun(processContext, updatedProcessHitList);
            return CollectionUtils.isEmpty(updatedProcessHitList);
        }, false, "策略前置资方过滤「降级营销方案二次过滤」异常");
    }

    private DownGradeStFilterReq buildDownGradeStFilterReq(LendRouteContextV3 context) {
        FundInfoV3 fundInfoV3 = context.getFundInfoV3();
        DownGradeStFilterReq req = new DownGradeStFilterReq();
        req.setUid(context.getLendRouteBoV3().getUid());
        req.setStage(fundInfoV3.getStage());
        req.setRepayTypeCode(fundInfoV3.getRepayTyeCode());

        Map<String, Object> leInnerFacts = context.getLendRouteBoV3().getLeInnerFacts();
        req.setProductCd(MapUtils.getString(leInnerFacts, BizDecisionBankRouteElementEnum.PRODUCT_CD.getKey()));
        req.setAnnualFeeRate(MapUtils.getString(leInnerFacts, BizDecisionBankRouteElementEnum.ACTUAL_ANNUAL_FEE_RATE.getKey()));

        return validator.requireVerified(req);
    }

    /**
     * @return true: 不满足规则被滤除
     */
    private boolean filterBankForDownGrade(LendRouteContextV3 context, String bankAssetId, DownGradeStFilterReq req, LinkedHashMap<String, Object> logMap) {
        FundConfigLendConfig lendConfig = getLendConfig(context.getLendRouteBoV3().getLendApplyBizSerial(), bankAssetId);
        if (ObjectUtils.isEmpty(lendConfig)) {
            logMap.put(bankAssetId, "lendConfig为空过滤");
            // 服务端埋点
            trackingService.trackingSTRecord(context, bankAssetId, "lendConfig", null, null, null, null);
            return true;
        }

        if (assetIdFilterFunctions.filterByStageAndAnnualFeeRate(bankAssetId, req.getStage(), req.getAnnualFeeRate(), lendConfig, req.getUid(), logMap)) {
            // 服务端埋点
            trackingService.trackingSTRecord(context, bankAssetId, "periodAmountMapping-minInterestRate/maxInterestRate",
                    JSON.toJSONString(lendConfig.getFundBasicConfigModule().getPeriodAmountMapping()), req.getAnnualFeeRate(), null, null);
            // 金额或年化利率过滤
            return true;
        }

        //还款方式是否支持
        boolean repayTypeFlag = isRepayTypeCanSupport(lendConfig,
                context.getLendRouteBoV3().fetchRepayTypeProductCdMap().get(req.getRepayTypeCode()));
        if (!repayTypeFlag) {
            logMap.put(bankAssetId, "还款方式过滤");
            // 服务端埋点
            trackingService.trackingSTRecord(context, bankAssetId, "supportLoanAndPay/financialProducts",
                    JSON.toJSONString(lendConfig.getFundBasicConfigModule().getFinancialProducts()),
                    req.getRepayTypeCode(),
                    context.getLendRouteBoV3().fetchRepayTypeProductCdMap().get(req.getRepayTypeCode()), null);
            return true;
        }

        return false;
    }

    private void assembleInnerFacts(LendRouteContextV3 context) {
        LendRouteV3Bo lendRouteBoV3 = context.getLendRouteBoV3();
        Map<String, Object> innerFacts = commonLendRoutePerformer.fetchReqFactsDownGrade(context.getLendRouteBoV3(), context.getFundInfoV3(), Lists.newArrayList(
                BizDecisionBankRouteElementEnum.PRODUCT_CD,
                BizDecisionBankRouteElementEnum.STAGE,
                BizDecisionBankRouteElementEnum.ACTUAL_ANNUAL_FEE_RATE
        ));
        lendRouteBoV3.fetchInnerFacts().putAll(innerFacts);
    }

    private void updateContextFacts(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        processContext.getFacts().putAll(context.getLendRouteBoV3().getLeInnerFacts());
    }

    private void candidateHitList(LendRouteContextV3 context) {
        for (RepaymentMethodBo repaymentMethodBo : context.getCustomerStrategyV3Bo().getSourceRepaymentMethodRespList()) {
            if (CollectionUtils.isNotEmpty(repaymentMethodBo.getRecommendedPeriodList())) {
                LinkedHashMap<Integer, List<PeriodBo>> recommendMap = distinguishMap(null, repaymentMethodBo.getRecommendedPeriodList());
                List<PeriodBo> recommendList = recommendMap.get(BizFlowConstants.RECOMMEND_STRATEGY_FLAG);
                if (CollectionUtils.isNotEmpty(recommendList))
                    buildCandidate(context, repaymentMethodBo, recommendList, "RR");
                List<PeriodBo> optionalList = recommendMap.get(BizFlowConstants.OPTIONAL_STRATEGY_FLAG);
                if (CollectionUtils.isNotEmpty(optionalList)) {
                    buildCandidate(context, repaymentMethodBo, optionalList, "RO");
                }
            }
            if (CollectionUtils.isNotEmpty(repaymentMethodBo.getOptionalPeriodList())) {
                LinkedHashMap<Integer, List<PeriodBo>> optionalMap = distinguishMap(null, repaymentMethodBo.getOptionalPeriodList());
                List<PeriodBo> recommendList = optionalMap.get(BizFlowConstants.RECOMMEND_STRATEGY_FLAG);
                if (CollectionUtils.isNotEmpty(recommendList))
                    buildCandidate(context, repaymentMethodBo, recommendList, "OR");
                List<PeriodBo> optionalList = optionalMap.get(BizFlowConstants.OPTIONAL_STRATEGY_FLAG);
                if (CollectionUtils.isNotEmpty(optionalList)) {
                    buildCandidate(context, repaymentMethodBo, optionalList, "OO");
                }
            }
        }
    }

    private void buildCandidate(LendRouteContextV3 context, RepaymentMethodBo repaymentMethodBo, List<PeriodBo> periodBos, String flagKey) {
        for (PeriodBo periodBo : periodBos) {
            List<String> hitList = context.getFundInfoV3().getProcessAfterAdmission().stream()
                    .filter(bankAsset -> filterCoreLogic(context, periodBo, bankAsset, repaymentMethodBo))
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(hitList)) {
                String key = flagKey
                        .concat("-")
                        .concat(repaymentMethodBo.getRepaymentMethodCode())
                        .concat("-")
                        .concat(String.valueOf(periodBo.getPeriodCode()));
                context.getFundInfoV3().getDownGradeHitList().put(key, hitList);
                context.getFundInfoV3().getDownGradeFlagMap().put(key, true);
            }
        }
    }

    private void initFilterData(LendRouteContextV3 context) {
        context.getFundInfoV3().setBank(null);
        context.getFundInfoV3().setAssetId(null);
        context.getFundInfoV3().setCanUseEquity(null);
        context.getFundInfoV3().setRepayTyeCode(context.getLendRouteBoV3().getRepayType());
        context.getFundInfoV3().setStage(context.getLendRouteBoV3().getStage());
    }


    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LEND_MATCH, contextSourceType = ContextSourceType.METHOD_PARAM)
    public boolean stLogic(@FlowNodeBizData(type = ContextBizDataType.PROXY) LendRouteContextV3 context) {
        initFilterData(context);
        Optional<RepaymentMethodBo> optionalRepayMethod = context
                .getCustomerStrategyV3Bo()
                .getSourceRepaymentMethodRespList()
                .stream()
                .filter(bo -> StringUtils.equals(bo.getRepaymentMethodCode(), context.getFundInfoV3().getRepayTyeCode())).findFirst();
        if (optionalRepayMethod.isEmpty()) {
            return false;
        }
        RepaymentMethodBo repayType = optionalRepayMethod.get();
        return findRepayType(context, repayType);
    }

    private boolean findRepayType(LendRouteContextV3 context, RepaymentMethodBo repayType) {
        //主选
        if (CollectionUtils.isNotEmpty(repayType.getRecommendedPeriodList())) {
            LinkedHashMap<Integer, List<PeriodBo>> recommendMap = distinguishMap(
                    context.getFundInfoV3().getStage(),
                    repayType.getRecommendedPeriodList());
            if (findRepaymentIsSupport(context, recommendMap, repayType)) {
                return true;
            }
        }
        if (CollectionUtils.isNotEmpty(repayType.getOptionalPeriodList())) {
            //备选
            LinkedHashMap<Integer, List<PeriodBo>> optionalMap = distinguishMap(
                    context.getFundInfoV3().getStage(),
                    repayType.getOptionalPeriodList());
            return findRepaymentIsSupport(context, optionalMap, repayType);
        }
        return false;
    }

    protected LinkedHashMap<Integer, List<PeriodBo>> distinguishMap(Integer stage, List<PeriodBo> periodBoList) {
        LinkedHashMap<Integer, List<PeriodBo>> linkedHashMap = new LinkedHashMap<>();
        if (!ObjectUtils.isEmpty(stage)) {
            periodBoList.stream()
                    .filter(periodResp -> periodResp.getPeriodCode().equals(stage))
                    .sorted(Comparator.comparing(PeriodBo::getPriority))
                    .forEach(periodResp -> putPeriodInMap(linkedHashMap, periodResp));
        } else {
            periodBoList.stream()
                    .sorted(Comparator.comparing(PeriodBo::getPriority))
                    .forEach(periodResp -> putPeriodInMap(linkedHashMap, periodResp));
        }
        return linkedHashMap;
    }

    private void putPeriodInMap(LinkedHashMap<Integer, List<PeriodBo>> linkedHashMap, PeriodBo periodBo) {
        //这里如果变动会不支持
        Integer key = periodBo.getPattern();
        if (!linkedHashMap.containsKey(key)) {
            List<PeriodBo> list = new ArrayList<>();
            linkedHashMap.put(key, list);
        }
        linkedHashMap.get(key).add(periodBo);
    }


    private boolean findRepaymentIsSupport(LendRouteContextV3 context,
                                           Map<Integer, List<PeriodBo>> map,
                                           RepaymentMethodBo repaymentMethodResp) {
        //优先
        List<PeriodBo> recommendList = map.get(BizFlowConstants.RECOMMEND_STRATEGY_FLAG);
        if (CollectionUtils.isNotEmpty(recommendList)) {
            return findStage(context, recommendList, repaymentMethodResp);
        }
        //可用
        List<PeriodBo> optionalList = map.get(BizFlowConstants.OPTIONAL_STRATEGY_FLAG);
        if (CollectionUtils.isNotEmpty(optionalList)) {
            return findStage(context, optionalList, repaymentMethodResp);
        }

        return false;
    }

    private boolean findStage(LendRouteContextV3 context, List<PeriodBo> periodRespList, RepaymentMethodBo repaymentMethodBo) {
        return periodRespList.stream().filter(periodBo -> stageLogic(context, periodBo, repaymentMethodBo))
                .min(Comparator.comparing(PeriodBo::getPriority)).isPresent();
    }

    private boolean stageLogic(LendRouteContextV3 context, PeriodBo periodBo, RepaymentMethodBo repaymentMethodBo) {
        return filterStage(context, periodBo) && filterLogic(context, periodBo, repaymentMethodBo);

    }

    private boolean filterStage(LendRouteContextV3 context, PeriodBo periodBo) {
        boolean flag = true;
        if (!ObjectUtils.isEmpty(context.getFundInfoV3().getStage())) {
            boolean filterStage = periodBo.getPeriodCode().equals(context.getFundInfoV3().getStage());
            if (!filterStage) {
                flag = false;
            }
        }
        return flag;
    }

    private boolean filterLogic(LendRouteContextV3 context, PeriodBo periodBo, RepaymentMethodBo repayType) {
        List<String> hitList = context.getFundInfoV3().getProcessAfterAdmission().stream()
                .filter(bankAsset -> filterCoreLogic(context, periodBo, bankAsset, repayType))
                .filter(bankAsset -> filterForStLogic(context, periodBo, bankAsset, repayType))
                .collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(hitList)) {
            context.getFundInfoV3().setProcessHitList(hitList);
            return true;
        }
        return false;
    }


    private boolean filterCoreLogic(LendRouteContextV3 context,
                                    PeriodBo periodBo,
                                    String bankAsset,
                                    RepaymentMethodBo repayType
    ) {
        //日志记录
        LinkedHashMap<String, Object> detailMap = buildLogMap(context, repayType.getRepaymentMethodCode(),
                periodBo.getPeriodCode(), BizFlowConstants.NARROW_WAY_C);

        boolean excludeFlag = isSpecialExclude(context, bankAsset);
        if (!excludeFlag) {
            detailMap.put(bankAsset, "特殊资方调用异常过滤");
            return false;
        }

        FundConfigLendConfig lendConfig = getLendConfig(context.getLendRouteBoV3().getLendApplyBizSerial(), bankAsset);
        if (ObjectUtils.isEmpty(lendConfig)) {
            detailMap.put(bankAsset, "lendRule为空过滤");
            // 服务端埋点
            trackingService.trackingSTRecord(context, bankAsset, "lendConfig", null, null, null, null);
            return false;
        }
        //资方期数是否支持
        boolean isBankSupport = isBankSupport(lendConfig, periodBo);
        if (!isBankSupport) {
            detailMap.put(bankAsset, "资方期数过滤");
            // 服务端埋点
            trackingService.trackingSTRecord(context, bankAsset, "periodAmountMapping",
                    JSON.toJSONString(lendConfig.getFundBasicConfigModule().getPeriodAmountMapping()),
                    String.valueOf(periodBo.getPeriodCode()), null, null);
            return false;
        }
        //资方与准入进行过滤 基本无效了 暂留
        boolean afterAdmissionFlag = isAfterAdmission(context, bankAsset);
        if (!afterAdmissionFlag) {
            detailMap.put(bankAsset, "资方准入过滤");
            return false;
        }

        //还款方式是否支持
        boolean repayTypeFlag = isRepayTypeCanSupport(lendConfig,
                context.getLendRouteBoV3().fetchRepayTypeProductCdMap().get(repayType.getRepaymentMethodCode()));
        if (!repayTypeFlag) {
            detailMap.put(bankAsset, "还款方式过滤");
            // 服务端埋点
            trackingService.trackingSTRecord(context, bankAsset, "supportLoanAndPay/financialProducts",
                    JSON.toJSONString(lendConfig.getFundBasicConfigModule().getFinancialProducts()),
                    repayType.getRepaymentMethodCode(),
                    context.getLendRouteBoV3().fetchRepayTypeProductCdMap().get(repayType.getRepaymentMethodCode()), null);
            return false;
        }
        //todo 稳定了要替换掉
        LinkedHashMap<String, Object> lendLogMap = new LinkedHashMap<>();
        boolean canLend = isCanLend(context, periodBo, bankAsset, lendLogMap);
        dealAmountOutRangeLog(lendLogMap, periodBo, bankAsset, repayType);
        if (!canLend) {
            detailMap.put(bankAsset, lendLogMap);
            //detailMap.put(bankAsset, "还款方式过滤");
            // 服务端埋点
            int lendAmount = context.getLendRouteBoV3().getLendAmount();
            PeriodAmountMapping fundBo = getBankLimitConfiguration(context, bankAsset, periodBo.getPeriodCode());
            trackingService.trackingSTRecord(context, bankAsset, "periodAmountMapping",
                    JSON.toJSONString(fundBo), String.valueOf(lendAmount), null, null);
            return false;
        }
        return true;
    }


    private boolean filterForStLogic(LendRouteContextV3 context, PeriodBo periodBo, String bankAsset, RepaymentMethodBo repayType) {
        LinkedHashMap<String, Object> detailMap = buildLogMap(context, repayType.getRepaymentMethodCode(),
                periodBo.getPeriodCode(), BizFlowConstants.NARROW_WAY_C);

        FundConfigLendConfig lendConfig = getLendConfig(context.getLendRouteBoV3().getLendApplyBizSerial(), bankAsset);
        if (ObjectUtils.isEmpty(lendConfig)) {
            detailMap.put(bankAsset, "lendRule为空过滤");
            // 服务端埋点
            trackingService.trackingSTRecord(context, bankAsset, "lendConfig", null, null, null, null);
            return false;
        }
        if (assetIdFilterFunctions.filterByStageAndAnnualFeeRate(bankAsset, periodBo.getPeriodCode(),
                MapUtils.getString(context.getLendRouteBoV3().getLeReqFacts(), BizDecisionBankRouteElementEnum.ACTUAL_ANNUAL_FEE_RATE.getKey()),
                lendConfig, context.getLendRouteBoV3().getUid(), detailMap)) {
            // 服务端埋点
            trackingService.trackingSTRecord(context, bankAsset, "periodAmountMapping-minInterestRate/maxInterestRate",
                    JSON.toJSONString(lendConfig.getFundBasicConfigModule().getPeriodAmountMapping()),
                    MapUtils.getString(context.getLendRouteBoV3().getLeReqFacts(),
                            BizDecisionBankRouteElementEnum.ACTUAL_ANNUAL_FEE_RATE.getKey()),
                    null, null);
            // 金额或年化利率过滤
            return false;
        }
        return true;
    }

    private boolean isBankSupport(FundConfigLendConfig lendConfig, PeriodBo periodBo) {
        if (CollectionUtils.isEmpty(lendConfig.getFundBasicConfigModule().getPeriodAmountMapping())) {
            return false;
        }
        return lendConfig.getFundBasicConfigModule().getPeriodAmountMapping().stream()
                .map(PeriodAmountMapping::getPeriod).toList()
                .contains(periodBo.getPeriodCode());

    }


    @Override
    public FundConfigLendConfig getLendConfig(String lendApplyBizSerial, String bankKey) {
        return fundConfigService.getLendConfig(bankKey);
    }

    /**
     * 处理金额超出范围的日志记录。
     *
     * @param lendLogMap 借贷日志映射，包含各种状态的标志。
     * @param periodBo   期间对象，包含周期代码等信息。
     * @param bankAsset  资方资产信息。
     * @param repayType  还款方式对象，包含还款方法代码等信息。
     *                   <p>
     *                   该方法主要检查借贷日志映射中是否存在特定的金额超出范围标志，并据此记录相应的日志信息。
     */
    private void dealAmountOutRangeLog(LinkedHashMap<String, Object> lendLogMap,
                                       PeriodBo periodBo,
                                       String bankAsset,
                                       RepaymentMethodBo repayType) {
        try {
            // 如果存在重资产非预借款金额超出范围的标志，记录日志
            if (null != lendLogMap.get("lendHeavyOutOfRange")) {
                log.info("重资产非预借款金额超出范围: 资方-{},期数-{},还款方式-{}", bankAsset, periodBo.getPeriodCode(), repayType.getRepaymentMethodCode());
            }
            // 如果存在重资产非预借款金额超出范围且被灰度拦截的标志，记录日志
            if (null != lendLogMap.get("lendOutOfRangeGray")) {
                log.info("重资产非预借款金额超出范围，但灰度拦截: 资方-{},期数-{},还款方式-{}", bankAsset, periodBo.getPeriodCode(), repayType.getRepaymentMethodCode());
            }
            // 如果存在重资产非预借款金额超出范围且击中二次路由逻辑的标志，记录日志
            if (null != lendLogMap.get("lendOutOfRange")) {
                log.info("重资产非预借款金额超出范围，击中二次路由逻辑: 资方-{},期数-{},还款方式-{}", bankAsset, periodBo.getPeriodCode(), repayType.getRepaymentMethodCode());
            }
        } catch (Exception e) {
            // 捕获异常并记录警告日志
            log.warn("dealAmountOutRangeLog error", e);
        }
    }

}
