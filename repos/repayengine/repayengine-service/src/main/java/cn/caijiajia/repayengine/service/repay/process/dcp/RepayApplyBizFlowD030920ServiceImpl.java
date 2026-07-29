package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByAmountRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.configuration.bo.RepayEngineLocalRepayChannelDecisionConfig;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillComposeStorage;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillDefinition;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillBuilder;
import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.LocalRepayChannelRoute;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.RepayChannelStrategyInputAssembler;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.RepayChannelStrategyRespParser;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 根据扣款拆单决策，完成扣款单
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowD030920ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RepayChannelStrategyInputAssembler repayChannelStrategyInputAssembler;

    @Autowired
    private RepayPropertyValidator validator;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D030920;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "根据扣款拆单决策完成扣款单「D030920」异常");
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
        return deductBill.getPayType() == PayType.DEBIT_CARD;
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
        Optional<RepayChannelStrategyResp> strategyRespOptional = routeFromRepaymentBill(repaymentBillHandleForDcp, localDecisionConfig);
        if (strategyRespOptional.isPresent()) {
            return strategyRespOptional.get();
        }
        Map<String, Object> routeFacts = repayChannelStrategyInputAssembler.assembleFactsBill(deductBill.getPayToolItem(), repaymentBillHandleForDcp.getRepayTrialPlanListComponent(), repayContext.getStageOrderContextMap(), repayContext.getStageOrderWrapperList());
        return LocalRepayChannelRoute.route(routeFacts, localDecisionConfig);
    }

    private Optional<RepayChannelStrategyResp> routeFromRepaymentBill(RepaymentBillHandleForDcp repaymentBillHandleForDcp, RepayEngineLocalRepayChannelDecisionConfig localDecisionConfig) {
        if (repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getPaymentTypeList().stream().anyMatch(payToolItem -> payToolItem.getPayType() == PayType.OVER_PAY)) {
            return Optional.of(localDecisionConfig.getBkStrategyResp());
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
//        storage.setStagePlanRepayComponentMap(repayTrialPlanListComponent.getStagePlanRepayComponentList().stream()
//                .collect(Collectors.toMap(StagePlanRepayComponent::getStagePlanNo, Function.identity())));
        return storage;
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
