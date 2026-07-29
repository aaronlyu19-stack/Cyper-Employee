package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.route.decisionroute.DecisionRouteFactCreator;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 扣款渠道策略入参
 * @author: wuqingwu
 * @create: 2024/04/03 13:59
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160026)
public class RepayApplyBizFlowPE160026ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private FundConfig fundConfig;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160026;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {

        RepayApplyContext context = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = context.getBo();
        Map<String, RepaymentBillHandleForDcp> map = repayApplyBo.getRepaymentBillHandleForDcpList().stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
        BaseRepaymentBill repaymentBill=  RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        RepaymentBillHandleForDcp repaymentBillHandleForDcp = map.get(repaymentBill.getRepaymentBillNo());
        List<PayToolItem> paymentTypeList = repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getPaymentTypeList();
        PayToolItem payToolItem = paymentTypeList.stream().filter(item -> PayType.isOnlinePay(item.getPayType())).findAny().orElse(paymentTypeList.get(0));
        boolean includeOverPay= paymentTypeList.stream().anyMatch(item -> item.getPayType() == PayType.OVER_PAY || item.getPayType() == PayType.COUPON_PAY || item.getPayType() == PayType.DEDUCT_PAY);

        //清除前一次策略结果
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT);
        processContext.getFacts().remove(RouteFactConstants.STRATEGY_PARAM_DEDUCT_BILL_LIST);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR);

        //特殊场景入参
        if(repaymentBill.getAssetBank() == BankEnum.SELF
                || (StringUtils.isNotBlank(repaymentBill.fetchExtInfo().getAssetId()) && repaymentBill.fetchExtInfo().getAssetId().equals(BankEnum.SELF.name()))
                || paymentTypeList.stream().anyMatch(item -> item.getPayType() == PayType.AO_OFFLINE_PAY)){
            Map<String, Object> routeFacts = Maps.newHashMap();
            routeFacts.put(RouteFactConstants.ASSET_BANK, BankEnum.SELF);
            routeFacts.put(RouteFactConstants.UID, context.getUid());
            routeFacts.put(RouteFactConstants.ASSET_ID, BankEnum.SELF);
            routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE, payToolItem.getPayType().name());
            routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_INCLUDE_OVER_PAY, includeOverPay);
            routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_REPAY_WAY, repayApplyBo.getRepayWay().name());
            processContext.addFacts(routeFacts);
            return;
        }

        //常规场景入参
        RepayTrialPlanListComponent repayTrialPlanListComponent = repaymentBillHandleForDcp.getRepayTrialPlanListComponent();
        Map<String, StageOrderContext> stageOrderContextMap = context.getStageOrderContextMap();
        List<StageOrderWrapper> stageOrderWrapperList = context.getStageOrderWrapperList();


        List<StagePlanRepayComponent> stagePlanRepayComponentList = repayTrialPlanListComponent.getStagePlanRepayComponentList();
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        Map<String, StageOrderContext.StagePlanContext> stagePlanContextMap = stageOrderContextMap.values().stream()
                .map(StageOrderContext::getStagePlanContextList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderContext.StagePlanContext::getStagePlanNo, Function.identity()));
        StageOrderWrapper.StagePlan stagePlan = stagePlanRepayComponentList.stream()
                .map(item -> stagePlanMap.get(item.getStagePlanNo()))
                .min(Comparator.comparing(StageOrderWrapper.StagePlan::getRepaymentDate))
                .orElseThrow(() -> REExceptionUtils.newServerException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND));
        boolean planAllPayOff = stagePlanRepayComponentList.stream()
                .map(item -> stagePlanContextMap.get(item.getStagePlanNo()))
                .map(StageOrderContext.StagePlanContext::getPlanAllPayOff)
                .allMatch(BooleanUtils::isTrue);

        List<String> repaySceneList = stagePlanRepayComponentList.stream().filter(item -> StringUtils.isNotBlank(item.getRepayScene())).map(StagePlanRepayComponent::getRepayScene).distinct().collect(Collectors.toList());

        String assetBank = repayTrialPlanListComponent.getAssetBank().name();
        String assetId = repayTrialPlanListComponent.getAssetId();
        String assetKey = assetBank + Constant.MIDDLE_LINE_SPLIT_CHAR + assetId;

        boolean anyBgStagePlanListPayOff =  anyBgStagePlanListPayOff(repayTrialPlanListComponent.getAssetBank(),assetId,stagePlanRepayComponentList, stagePlanContextMap);


        Map<String, Object> routeFacts = Maps.newHashMap();
        routeFacts.put(RouteFactConstants.ASSET_BANK, assetBank);
        routeFacts.put(RouteFactConstants.ASSET_ID, assetId);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE, payToolItem.getPayType().name());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ALL_AMOUNT_REPAY, planAllPayOff);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_COMPONENTS, stagePlanRepayComponentList.stream()
                .map(planItem -> stagePlanMap.get(planItem.getStagePlanNo()))
                .anyMatch(DecisionRouteFactCreator::calcDownAmountForStagePlan));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_ALL_COMPONENTS,  stagePlanRepayComponentList.stream()
                .map(planItem -> stagePlanMap.get(planItem.getStagePlanNo()))
                .anyMatch(DecisionRouteFactCreator::calcDownAllAmount));
        Boolean protocolPaymentConfig = fundConfig.getProtocolPaymentConfig(assetBank, assetId);

        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ASSET_PAY_OFF, anyBgStagePlanListPayOff);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_DAYS, fundConfig.getIsOverdueLimit(stagePlan.getRepaymentDate(), assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_TIME, fundConfig.getIsOverdueLimitTime(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_CUT_DEDUCT, fundConfig.checkCutDeductTime(stagePlan.getRepaymentDate(),assetBank,assetId));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_IN_DARK_TIME, fundConfig.compareNowAndExeDate(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR, fundConfig.getCompensator(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_WAY, fundConfig.getDeductWay(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PROJECT_IS_END, fundConfig.checkProjectEnd(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_COMPONENT, fundConfig.getFundDeductComponent(assetBank,assetId));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PROTOCOL_PAYMENT_CONFIG, protocolPaymentConfig);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_CARD_FUND_SIGNED, bankGateWayClient.isFundSigned(assetBank,context.getUid(),protocolPaymentConfig,repayTrialPlanListComponent.getPaymentTypeList()));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_INCLUDE_ORDER_NUM, stagePlanRepayComponentList.stream().map(StagePlanRepayComponent::getStageOrderNo).distinct().count());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_REPAY_SCENE_LIST, repaySceneList);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_INCLUDE_OVER_PAY, includeOverPay);
        routeFacts.put(RouteFactConstants.UID, context.getUid());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_REPAY_WAY, repayApplyBo.getRepayWay().name());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_FUND_TAG, repaymentBill.fetchExtInfo().getFundTag());
        processContext.addFacts(routeFacts);

    }


    private boolean anyBgStagePlanListPayOff(BankEnum assetBank,String assetId, List<StagePlanRepayComponent> stagePlanRepayComponentList, Map<String, StageOrderContext.StagePlanContext> stagePlanContextMap) {
        //策略入参默认处理，已配置的资金包不需要获取资方状态，按照资方已结清处理。主要针对历史老资金包和FOCUS_LOAN包。
        if(configFunctions.checkBankAsset(assetBank.name(),assetId)){
            return true;
        }
        return stagePlanRepayComponentList.stream()
                .map(item -> stagePlanContextMap.get(item.getStagePlanNo()))
                .map(StageOrderContext.StagePlanContext::getFundPayOff)
                .anyMatch(BooleanUtils::isTrue);
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
