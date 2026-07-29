package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.RepayTxnModel;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.bill.ByAmountRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.client.FacadeBankGateWayClient;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.route.decisionroute.DecisionRouteFactCreator;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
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
 * @description: 扣款渠道策略封装入参
 * @author: wuqingwu
 * @create: 2023/05/11 17:49
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030026)
public class RepayApplyBizFlowPE030026ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private FundConfig fundConfig;
    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030026;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        processContext.getFacts().put(Constant.REPAYENGINE_GRAY_VERSION_KEY, Constant.REPAYENGINE_APPLY_SUBMIT_ENJOYPAY_V3_3_0);
        try {

            RepayApplyContext context = (RepayApplyContext) processContext.getRequestParam();
            RepayApplyBo repayApplyBo = context.getBo();
            Map<String, RepaymentBillHandleForDcp> map = repayApplyBo.getRepaymentBillHandleForDcpList().stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
            ByAmountRepaymentBill repaymentBill= (ByAmountRepaymentBill) RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
            RepaymentBillHandleForDcp repaymentBillHandleForDcp = map.get(repaymentBill.getRepaymentBillNo());
            List<PayToolItem> paymentTypeList = repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getPaymentTypeList();
            PayToolItem payToolItem = paymentTypeList.stream().filter(item -> item.getPayType() == PayType.DEBIT_CARD || item.getPayType() == PayType.ALIPAY_SDK || item.getPayType() == PayType.ALIPAY_API || item.getPayType() == PayType.WECHAT_PAY).findAny().orElse(paymentTypeList.get(0));
            boolean includeOverPay= paymentTypeList.stream().anyMatch(item -> item.getPayType() == PayType.OVER_PAY || item.getPayType() == PayType.COUPON_PAY || item.getPayType() == PayType.DEDUCT_PAY);

            //清除前一次策略结果
            processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT);
            processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_PAYMENT_DEDUCT_SUPPORTED);
            processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_THREE_PARTY_SPLIT_ACCOUNT);
            processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_SPLIT_PROFITS_TYPE);
            processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_CAN_SPLIT);
            processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_NEED_FUND_CHECK_DEDUCT);
            processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_PAYMENT_DDK_BIZCODE);
            processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_PRINCIPAL_REPAY_CHANNEL);
            processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_PRINCIPAL_BIZ_CODE);
            processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_FEE_REPAY_CHANNEL);
            processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_FEE_BIZ_CODE);

            if(repaymentBill.getAssetBank() == BankEnum.SELF
                    || (StringUtils.isNotBlank(repaymentBill.fetchExtInfo().getAssetId()) && repaymentBill.fetchExtInfo().getAssetId().equals(BankEnum.SELF.name()))
                    || paymentTypeList.stream().anyMatch(item -> item.getPayType() == PayType.AO_OFFLINE_PAY)){
                Map<String, Object> routeFacts = Maps.newHashMap();
                routeFacts.put(RouteFactConstants.ASSET_BANK, BankEnum.SELF);
                routeFacts.put(RouteFactConstants.ASSET_ID, BankEnum.SELF);
                routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE, payToolItem.getPayType().name());
                routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_INCLUDE_OVER_PAY, includeOverPay);
                routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_REPAY_WAY, repayApplyBo.getRepayWay().name());
                processContext.addFacts(routeFacts);
                return;
            }
            Map<String, Object> routeFacts = routeRepayChannelStrategyResp(context, repaymentBillHandleForDcp, payToolItem);
            routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_INCLUDE_OVER_PAY, includeOverPay);
            routeFacts.put(RouteFactConstants.UID, context.getUid());
            routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_REPAY_WAY, repayApplyBo.getRepayWay().name());
            routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_FUND_TAG, repaymentBill.fetchExtInfo().getFundTag());
            processContext.addFacts(routeFacts);
        } catch (Exception e) {
            RE_LOG.warn(e, "PE030026节点处理发生异常");
            throw e;
        }
    }


    private Map<String, Object> routeRepayChannelStrategyResp(RepayApplyContext repayContext, RepaymentBillHandleForDcp repaymentBillHandleForDcp, PayToolItem payToolItem) {
        return assembleFactsBill(payToolItem, repaymentBillHandleForDcp.getRepayTrialPlanListComponent(), repayContext.getStageOrderContextMap(), repayContext.getStageOrderWrapperList());
    }

    /**
     * 计算并返回蚁盾输入项
     */
    public Map<String, Object> assembleFactsBill(PayToolItem payToolItem, RepayTrialPlanListComponent repayTrialPlanListComponent, Map<String, StageOrderContext> stageOrderContextMap, List<StageOrderWrapper> stageOrderWrapperList) {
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
        List<RepayTxnModel> repayTxnModelList = stagePlanRepayComponentList.stream().filter(item -> item.getRepayTxnModel() != null).map(StagePlanRepayComponent::getRepayTxnModel).distinct().collect(Collectors.toList());

        boolean anyBgStagePlanListPayOff =  anyBgStagePlanListPayOff(repayTrialPlanListComponent.getAssetBank(),repayTrialPlanListComponent.getAssetId(),stagePlanRepayComponentList, stagePlanContextMap);
        String assetKey = repayTrialPlanListComponent.getAssetBank().name() + Constant.MIDDLE_LINE_SPLIT_CHAR + repayTrialPlanListComponent.getAssetId();

        Map<String, Object> routeFacts = Maps.newHashMap();
        routeFacts.put(RouteFactConstants.ASSET_BANK, repayTrialPlanListComponent.getAssetBank().name());
        routeFacts.put(RouteFactConstants.ASSET_ID, repayTrialPlanListComponent.getAssetId());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE, payToolItem.getPayType().name());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ALL_AMOUNT_REPAY, planAllPayOff);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_COMPONENTS, stagePlanRepayComponentList.stream()
                .map(planItem -> stagePlanMap.get(planItem.getStagePlanNo()))
                .anyMatch(DecisionRouteFactCreator::calcDownAmountForStagePlan));

        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ASSET_PAY_OFF, anyBgStagePlanListPayOff);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_DAYS, fundConfig.getIsOverdueLimit(stagePlan.getRepaymentDate(), assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_TIME, fundConfig.getIsOverdueLimitTime(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_IN_DARK_TIME, fundConfig.compareNowAndExeDate(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR, fundConfig.getCompensator(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_WAY, fundConfig.getDeductWay(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PROJECT_IS_END, fundConfig.checkProjectEnd(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_INCLUDE_ORDER_NUM, stagePlanRepayComponentList.stream().map(StagePlanRepayComponent::getStageOrderNo).distinct().count());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_REPAY_TXN_MODEL_LIST, CollectionUtils.isEmpty(repayTxnModelList) ? Lists.newArrayList() : repayTxnModelList.stream().map(RepayTxnModel::name).distinct().collect(Collectors.toList()));
        return routeFacts;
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
