package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ComponentInfoEnum;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepayTotalComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayTotalComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByAmountRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.configuration.bo.RepayEngineLocalRepayChannelDecisionConfig;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillComposeStorage;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillDefinition;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillBuilder;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.LocalRepayChannelRoute;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.RepayChannelStrategyInputAssembler;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.RepayChannelStrategyRespParser;
import cn.caijiajia.repayengine.service.route.utils.RouteConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 扣款拆单决策拆单
 * @author: wuqingwu
 * @create: 2021/08/16 14:07
 */
@Slf4j
@Builder
@Getter
@Setter
@Deprecated
public class RepayApplyBizFlowPE030920ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RepayChannelStrategyInputAssembler repayChannelStrategyInputAssembler;

    @Autowired
    private RepayPropertyValidator validator;

    @Autowired
    private RepayEngineFunctions functions;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030920;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "根据扣款拆单决策完成扣款单「PE030920」异常");
            repayContext.setMessage(e.getMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayContext) {
        Map<String, RepaymentBillHandleForDcp> map = repayContext.getBo().getRepaymentBillHandleForDcpList().stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
        for (BaseRepaymentBill baseRepaymentBill : repayContext.getBo().getRepaymentBillList()) {
            ByAmountRepaymentBill repaymentBill = (ByAmountRepaymentBill) baseRepaymentBill;
            RepaymentBillHandleForDcp repaymentBillHandleForDcp = map.get(repaymentBill.getRepaymentBillNo());
            RepayEngineLocalRepayChannelDecisionConfig localDecisionConfig = configs.getRepayEngineLocalRepayChannelDecisionConfig();
            if (!decisionRepayChannelForRepaymentBill(repaymentBillHandleForDcp.getRepayTrialPlanListComponent(), localDecisionConfig)) {
                continue;
            }
            Iterator<BaseDeductBill> deductBillIterator = repaymentBill.getDeductBillList().iterator();
            List<BaseDeductBill> deductBillListPostDecisionTotal = Lists.newArrayList();
            while (deductBillIterator.hasNext()) {
                BaseDeductBill deductBill = deductBillIterator.next();
                if (!decisionRepayChannelForDeductBill(deductBill)) {
                    continue;
                }
                deductBillIterator.remove();
                List<BaseDeductBill> deductBillListPostDecision = decisionByLocalRepayChannelStrategy(repayContext, repaymentBillHandleForDcp, deductBill, localDecisionConfig);
                deductBillListPostDecisionTotal.addAll(deductBillListPostDecision);
            }
            repaymentBill.getDeductBillList().addAll(deductBillListPostDecisionTotal);
        }
    }

    private boolean decisionRepayChannelForDeductBill(BaseDeductBill deductBill) {
        return deductBill.getPayType() == PayType.DEBIT_CARD || deductBill.getPayType() == PayType.ALIPAY_SDK || deductBill.getPayType() == PayType.ALIPAY_API;
    }

    private boolean decisionRepayChannelForRepaymentBill(RepayTrialPlanListComponent repayTrialPlanListComponent, RepayEngineLocalRepayChannelDecisionConfig localDecisionConfig) {
        return RepayEngineLocalRepayChannelDecisionConfig.useLocalRoute(repayTrialPlanListComponent.getAssetBank(), repayTrialPlanListComponent.getAssetId(), localDecisionConfig);
    }

    private List<BaseDeductBill> decisionByLocalRepayChannelStrategy(RepayApplyContext repayContext, RepaymentBillHandleForDcp repaymentBillHandleForDcp, BaseDeductBill deductBill, RepayEngineLocalRepayChannelDecisionConfig localDecisionConfig) {
        RepayChannelStrategyResp strategyResp = routeRepayChannelStrategyResp(repayContext, repaymentBillHandleForDcp, deductBill, localDecisionConfig);
        List<DeductBillDefinition> deductBillDefinitionList = resolveBillDefinitionList(strategyResp, deductBill.getPayType());
        DeductBillComposeStorage storage = simpleBuildDeductBillComposeStorageList(deductBillDefinitionList, repaymentBillHandleForDcp);
        return Lists.newArrayList(DeductBillBuilder.assembleDeductBillComposeStorage(storage, deductBill));
    }

    private RepayChannelStrategyResp routeRepayChannelStrategyResp(RepayApplyContext repayContext, RepaymentBillHandleForDcp repaymentBillHandleForDcp, BaseDeductBill deductBill, RepayEngineLocalRepayChannelDecisionConfig localDecisionConfig) {
        Map<String, Object> routeFacts = repayChannelStrategyInputAssembler.assembleFactsBill(deductBill.getPayToolItem(), repaymentBillHandleForDcp.getRepayTrialPlanListComponent(), repayContext.getStageOrderContextMap(), repayContext.getStageOrderWrapperList());
        Optional<RepayChannelStrategyResp> strategyRespOptional = routeFromRepaymentBill(repaymentBillHandleForDcp, localDecisionConfig,routeFacts);
        if (strategyRespOptional.isPresent()) {
            return strategyRespOptional.get();
        }
        return LocalRepayChannelRoute.route(routeFacts, localDecisionConfig);
    }

    private Optional<RepayChannelStrategyResp> routeFromRepaymentBill(RepaymentBillHandleForDcp repaymentBillHandleForDcp, RepayEngineLocalRepayChannelDecisionConfig localDecisionConfig,Map<String, Object> routeFacts) {
        //如果有溢缴款。优惠券同时还款时则不进行三方分账，固定逻辑。
        if (repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getPaymentTypeList().stream().anyMatch(
                payToolItem -> payToolItem.getPayType() == PayType.OVER_PAY || payToolItem.getPayType() == PayType.COUPON_PAY || payToolItem.getPayType() == PayType.DEDUCT_PAY)) {
            if(repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getAssetId().endsWith("FDB")){//反担保包特殊逻辑，时间问题，目前只有FOCUS_LOAN_ZHX_FDB会进到此逻辑，后续如新增需关注此处。
                //资方已结清，全部SHUHE_BK兜底扣
                if(BooleanUtils.isTrue(RouteConvertUtils.toBoolean(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_IS_ASSET_PAY_OFF)))){
                    return Optional.of(LocalRepayChannelRoute.rebuildStrategyResp(localDecisionConfig.getBkStrategyResp(),
                            CommonConst.SHUHE + CommonConst.BIZ_CODE_END_BAR_BK));//shuhez兜底
                }
                return Optional.of(LocalRepayChannelRoute.rebuildStrategyResp(localDecisionConfig.getBkStrategyResp(),
                        REUtils.calcBkBizCode(RouteConvertUtils.toStr(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR)))));//兜底方-兜底
            }
            return Optional.of(LocalRepayChannelRoute.rebuildStrategyResp(localDecisionConfig.getBkStrategyResp(),
                    REUtils.calcBkBizCode(RouteConvertUtils.toStr(routeFacts.get(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR)))));//兜底方-兜底
        }
        return Optional.empty();
    }

    /**
     * 目前扣款单构造方法简陋，后续需重构，局限性如下：
     * 1. 一个repaymentBill中，卡支付只支持初拆为一个扣款单
     * 2. 该扣款单包含repaymentbill中所有涉及到的分期
     */
    private DeductBillComposeStorage simpleBuildDeductBillComposeStorageList(List<DeductBillDefinition> deductBillDefinitionList, RepaymentBillHandleForDcp repaymentBillHandleForDcp) {
        if (CollectionUtils.size(deductBillDefinitionList) != 1) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.DEDUCT_STRATEGY_RESULT_DEAL_ERROR.getMsg(), deductBillDefinitionList));
            throw REExceptionUtils.newClientException(ErrorCode.DEDUCT_STRATEGY_RESULT_DEAL_ERROR);
        }
        return buildDeductBillComposeStorage(deductBillDefinitionList.get(0), repaymentBillHandleForDcp.getRepayTrialPlanListComponent());
    }

    private DeductBillComposeStorage buildDeductBillComposeStorage(DeductBillDefinition deductBillDefinition, RepayTrialPlanListComponent repayTrialPlanListComponent) {
        DeductBillComposeStorage storage = new DeductBillComposeStorage();
        storage.setDeductBillDefinition(deductBillDefinition);
        storage.setStagePlanRepayComponentMap(buildComponentMap(repayTrialPlanListComponent.getStagePlanRepayComponentList()));
        return storage;
    }

    private Map<String, StagePlanRepayTotalComponent> buildComponentMap(List<StagePlanRepayComponent> stagePlanRepayComponentList) {
        List<StagePlanRepayTotalComponent> stagePlanRepayTotalComponentList = Lists.newArrayList();
        stagePlanRepayComponentList.forEach(stagePlanRepayComponent ->{
            stagePlanRepayTotalComponentList.add(StagePlanRepayTotalComponent.builder()
                    .billNo(stagePlanRepayComponent.getBillNo())
                    .stageNo(stagePlanRepayComponent.getStageNo())
                    .stageOrderNo(stagePlanRepayComponent.getStageOrderNo())
                    .stagePlanNo(stagePlanRepayComponent.getStagePlanNo())
                    .repayComponentInfoList(buildRepayComponentInfo(stagePlanRepayComponent.getRepayComponentInfoList()))
                    .build());
        });
        return stagePlanRepayTotalComponentList.stream()
                .collect(Collectors.toMap(StagePlanRepayTotalComponent::getStagePlanNo, Function.identity()));
    }

    private List<RepayTotalComponentInfo> buildRepayComponentInfo(List<RepayComponentInfo> repayComponentInfoList) {
        List<RepayTotalComponentInfo> repayTotalComponentInfoList = Lists.newArrayList();
        repayComponentInfoList.forEach(repayComponentInfo -> {
                    repayTotalComponentInfoList.add(RepayTotalComponentInfo.builder()
                            .repayAmount(repayComponentInfo.getRepayAmount())
                            .componentsEnum(ComponentInfoEnum.valueOf(repayComponentInfo.getComponentsEnum().name()))
                            .build());
        });
        return repayTotalComponentInfoList;
    }

    /**
     * 根据蚁盾决策结果，还款试算结果，支付工具等，构建「DeductBill 元数据定义」
     */
    private List<DeductBillDefinition> resolveBillDefinitionList(RepayChannelStrategyResp repayChannelStrategyResp, PayType payType) {
        List<DeductBillDefinition> deductBillDefinitionList;
        if (payType == PayType.AO_OFFLINE_PAY || payType == PayType.WECHAT_PAY) {
            deductBillDefinitionList = RepayChannelStrategyRespParser.buildMergedDeductBillDefinition();
        } else {
            deductBillDefinitionList = RepayChannelStrategyRespParser.resolveDeductBillDefinitionList(repayChannelStrategyResp);
        }
        deductBillDefinitionList.forEach(validator::validate);
        return deductBillDefinitionList;
    }
}
