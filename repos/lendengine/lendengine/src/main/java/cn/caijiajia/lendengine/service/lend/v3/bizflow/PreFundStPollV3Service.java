package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.IPreAdSupportService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.AssetIdFilterFunctions;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.service.tracking.TrackingService;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PreFundStPollV3Service extends BizFlowLendService implements IPreAdSupportService {

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private AssetIdFilterFunctions assetIdFilterFunctions;

    @Autowired
    private TrackingService trackingService;

    @Override
    public String getBizNodeName() {
        return "策略前置(轮询)节点";
    }

    @Override
    @FlowOrder
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LEND_MATCH, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        // 初始化资方还款方式
        Map<String, String> repayTypeProductCdMap = context.getLendRouteBoV3().fetchRepayTypeProductCdMap();
        repayTypeProductCdMap.put(context.getLendRouteBoV3().getRepayType(), context.getLendRouteBoV3().getProductCd());
        LendRouteV3Utils.buildFundRepayTypesByProductCd(context, fundConfigService);
        if (!pollLogic(context)) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_ASSET_V3, ErrorRspCode.NO_HIT_SORT_POLL_LIST.getMsg(), context);
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.NO_HIT_SORT_POLL_LIST);
        }
        LendRouteV3Utils.setNeedStrategyAssetIdsToYiDun(processContext, context.getFundInfoV3().getProcessHitList());
        // 打印策略前置节点执行结果埋点
        trackingService.trackingSTRecord(context, null, "preFundStPollResult", null, null, null, context.getFundInfoV3().getProcessHitList());
        return createSuccessProcessResult();
    }

    private boolean pollLogic(LendRouteContextV3 context) {
        return findRepayType(context);
    }

    private boolean findRepayType(LendRouteContextV3 context) {
        return context.getFundInfoV3().getAssetRepayTypes().stream().anyMatch(repayTypeBo -> isRepaySupport(context, repayTypeBo));
    }

    private boolean isRepaySupport(LendRouteContextV3 context, RepayTypeBoV3 repaymentBo) {
        String repayType = context.getLendRouteBoV3().getRepayType();
        boolean flag = ObjectUtils.isEmpty(repayType) || StringUtils.equals(repayType, repaymentBo.getRepayTypCode());
        if (!flag) {
            return false;
        }
        if (CollectionUtils.isEmpty(repaymentBo.getStageBoV3List())) {
            return false;
        }
        return repaymentBo.getStageBoV3List().stream().map(StageBoV3::getStage)
                .distinct().anyMatch(stage -> {
                    if (context.getLendRouteBoV3().getStage().equals(stage)) {
                        List<String> hitList = context.getFundInfoV3().getProcessAfterAdmission().stream()
                                .filter(bankAsset -> bankFilter(context, bankAsset, repaymentBo.getRepayTypCode(), stage))
                                .collect(Collectors.toList());

                        if (CollectionUtils.isNotEmpty(hitList)) {
                            context.getFundInfoV3().setProcessHitList(hitList);
                            return true;
                        }
                    }
                    return false;
                });
    }

    private boolean bankFilter(LendRouteContextV3 context,
                               String bankAsset,
                               String repayType, Integer stage) {
        FundConfigLendConfig lendConfig = getLendConfig(context.getLendRouteBoV3().getLendApplyBizSerial(), bankAsset);
        List<String> recordLendWarn = recordLendRuleWarn(context);
        if (ObjectUtils.isEmpty(lendConfig)) {
            recordLendWarn.add(bankAsset);
            return false;
        }
        return filterCoreLogic(context, bankAsset, lendConfig, repayType, stage);

    }

    private boolean filterCoreLogic(LendRouteContextV3 context, String bankAsset,
                                    FundConfigLendConfig lendConfig, String repayType,
                                    Integer stage) {
        LinkedHashMap<String, Object> detailMap = buildLogMap(context, repayType, stage, BizFlowConstants.NARROW_WAY_F);

        List<PeriodAmountMapping> periodAmountMappings = lendConfig.getFundBasicConfigModule().getPeriodAmountMapping();
        Optional<PeriodAmountMapping> optionalPeriodAmountMapping = periodAmountMappings.
                stream().filter(period -> period.getPeriod().equals(stage)).findFirst();
        //期数过滤
        boolean stageSupport = optionalPeriodAmountMapping.isPresent();
        if (!stageSupport) {
            detailMap.put(bankAsset, "资方期数过滤");
            // 服务端埋点
            trackingService.trackingSTRecord(context, bankAsset, "periodAmountMapping",
                    JSON.toJSONString(lendConfig.getFundBasicConfigModule().getPeriodAmountMapping()),
                    String.valueOf(stage), null, null);
            return false;
        }
        PeriodAmountMapping periodAmountMapping = optionalPeriodAmountMapping.get();
        //还款方式过滤
        boolean repayTypeFlag = isRepayTypeCanSupport(lendConfig,
                context.getLendRouteBoV3().fetchRepayTypeProductCdMap().get(repayType));
        if (!repayTypeFlag) {
            detailMap.put(bankAsset, "还款方式过滤");
            // 服务端埋点
            trackingService.trackingSTRecord(context, bankAsset, "supportLoanAndPay/financialProducts",
                    JSON.toJSONString(lendConfig.getFundBasicConfigModule().getFinancialProducts()), repayType,
                    context.getLendRouteBoV3().fetchRepayTypeProductCdMap().get(repayType), null);
            return false;
        }

        if (assetIdFilterFunctions.filterByStageAndAnnualFeeRate(bankAsset, stage,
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

        //金额过滤
        boolean isCanLend = isCanLend(context, periodAmountMapping);
        if (!isCanLend) {
            detailMap.put(bankAsset, "借款金额过滤");
            // 服务端埋点
            trackingService.trackingSTRecord(context, bankAsset, "periodAmountMapping",
                    JSON.toJSONString(periodAmountMapping), String.valueOf(context.getLendRouteBoV3().getLendAmount()), null, null);
            return false;
        }
        //资方与准入进行过滤
        boolean afterAdmissionFlag = isAfterAdmission(context, bankAsset);
        if (!afterAdmissionFlag) {
            detailMap.put(bankAsset, "资方准入过滤");
            return false;
        }
        return true;
    }

    private boolean isCanLend(LendRouteContextV3 context, PeriodAmountMapping periodAmountMapping) {
        Integer lendAmount = context.getLendRouteBoV3().getLendAmount();
        return lendAmount >= periodAmountMapping.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI
                && lendAmount <= periodAmountMapping.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI;
    }


    @Override
    public FundConfigLendConfig getLendConfig(String lendApplyBizSerial, String bankKey) {
        return fundConfigService.getLendConfig(bankKey);
    }

}
