package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.calendar.ICalendarService;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.route.decisionroute.DecisionRouteFactCreator;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;


/**
 * @author limingliang
 */
@Slf4j
@Getter
@Setter
@Builder
public class RepayRouteP040026S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_ROUTE_PROCESS_NODE_P040026S4;
    }

    @Override
    public void destroy() {
    }

    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Autowired
    private FundConfig fundConfig;
    @Autowired
    private ICalendarService calendarService;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = repayContext.getBo();

        //添加还款视图埋点
        repayFlowTraceProxy.repayApplyStrategy(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());


        Map<String, Object> routeFacts = Maps.newHashMap();
        String payType = getPayType(repayContext.getBo().getPayToolItemList());
        boolean packRepay = repayApplyBo.getStagePlanItemList().stream().map(StagePlanItem::getStageOrderNo).distinct().count() > 1;
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE, payType);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_PACK_REPAY, packRepay);
        if(PayType.ALIPAY_SDK.name().equals(payType) && packRepay){
            //只有支付宝支付且是多订单打包还款时才会走到此逻辑，一笔还款交易只调用一次策略。
            processContext.addFacts(routeFacts);
            return;
        }
        //走到此逻辑时，必定是按照订单分多次调策略。所以必为false。
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_PACK_REPAY, false);
        //找到当前正在决策的流程
        BaseRepaymentBill repaymentBill = repayApplyBo.getRepaymentBillList().stream().filter(repaymentItem -> BooleanUtils.isFalse(repaymentItem.getDecisionRoute())).findAny().get();

        List<StagePlanItem> stagePlanItemList = repaymentBill.getStageOrderItemList().stream().map(StageOrderItem::getStagePlanItemList).flatMap(Collection::stream).collect(Collectors.toList());
        StagePlanItem srcStagePlanItem = stagePlanItemList.stream().min(Comparator.comparing(StagePlanItem::getRepaymentDate)).orElseThrow(() -> REExceptionUtils.newServerException(ErrorCode.ERROR));
        //通过上述分期号获取原始的请求分期信息
        StagePlanItem stagePlanItem = repayApplyBo.getStagePlanItemList().stream()
                .filter(item -> item.getStagePlanNo().equals(srcStagePlanItem.getStagePlanNo())).findAny().get();


        routeFacts.put(RouteFactConstants.ASSET_BANK, stagePlanItem.getAssetBank().name());
        routeFacts.put(RouteFactConstants.ASSET_ID, stagePlanItem.getAssetId());

        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ALL_AMOUNT_REPAY, !DecisionRouteFactCreator.calcPartRepayByPlanAmount(
                repayApplyBo.getStagePlanItemList().stream()
                        .filter(item -> stagePlanItemList.stream().map(StagePlanItem::getStagePlanNo).collect(Collectors.toList())
                                        .contains(item.getStagePlanNo())).collect(Collectors.toList()),
                BooleanUtils.isTrue(repaymentBill.fetchExtInfo().getEarlySettle()),
                repaymentBill.getRepayAmount())
        );
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_COMPONENTS, stagePlanItemList.stream().anyMatch(DecisionRouteFactCreator::calcDownAmountForStagePlan));

        String assetKey = new StringBuffer(stagePlanItem.getAssetBank().name())
                .append(Constant.MIDDLE_LINE_SPLIT_CHAR).append(stagePlanItem.getAssetId()).toString();

        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ASSET_PAY_OFF, getBankStatusByPlan(stagePlanItem.getAssetId(),stagePlanItem.getAssetBank().name(), stagePlanItem.getStageOrderNo(), repayContext.getUid(),stagePlanItemList));//资方结清标记
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_DAYS, fundConfig.getIsOverdueLimit(stagePlanItem.getRepaymentDate(), assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_TIME, fundConfig.getIsOverdueLimitTime(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_IN_DARK_TIME, fundConfig.compareNowAndExeDate(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR, fundConfig.getCompensator(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_WAY, fundConfig.getDeductWay(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PROJECT_IS_END, fundConfig.checkProjectEnd(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_BUSINESS_TYPE, stagePlanItem.getBusinessType().name());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_ORDER_NO, stagePlanItem.getStageOrderNo());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_REPAY_WAY, repayApplyBo.getRepayWay().name());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_EARLY_SETTLE, repaymentBill.fetchExtInfo().getEarlySettle());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_WORK_DAY, calendarService.checkFundcoreWorkDayConf(stagePlanItem.getAssetBank(), DateUtil.toShortDateString()));

        processContext.addFacts(routeFacts);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_PAYMENT_DEDUCT_SUPPORTED);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_THREE_PARTY_SPLIT_ACCOUNT);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_SPLIT_PROFITS_TYPE);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_PRINCIPAL_REPAY_CHANNEL);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_PRINCIPAL_BIZ_CODE);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_FEE_REPAY_CHANNEL);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_FEE_BIZ_CODE);
    }

    private Boolean getBankStatusByPlan(String assetId,String bankName, String orderNo, String uid,
                                        List<StagePlanItem> stagePlanItemList) {
        //策略入参默认处理，已配置的资金包不需要获取资方状态，按照资方已结清处理。主要针对历史老资金包。
        if(configFunctions.checkBankAsset(bankName,assetId)){
            return true;
        }
        BankStageOrderBo bankStageOrderBo = getBankStageOrderBo(bankName,orderNo,uid);
        if (CollectionUtils.isEmpty(bankStageOrderBo.getStagePlans())) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND, orderNo);
        }
        List<BankStagePlanBo> repayStagePlans = bankStageOrderBo.getStagePlans().stream().filter(
                t -> stagePlanItemList.stream().anyMatch(t2 -> t2.getStageNo() == t.getStageNo())
        ).collect(Collectors.toList());
        return repayStagePlans.stream().anyMatch(item -> StagePlanStatusEnum.PAY_OFF.name().equals(item.getFundStatus()));
    }

    private String getPayType(List<PayToolItem> payToolItemList) {
        if (payToolItemList.size() != 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAY_TOOL_ERROR, JSON.toJSONString(payToolItemList));
        }
        return payToolItemList.get(0).getPayType().name();
    }

    private BankStageOrderBo getBankStageOrderBo(String bankName, String orderNo, String uid) {
        GetStageOrderReq getStageOrderReq = GetStageOrderReq.builder()
                .orderNo(orderNo)
                .bank(bankName)
                .uid(uid)
                .build();
        BankStageOrderBo stageOrder = bankGateWayClient.getStageOrder(getStageOrderReq);
        if (Objects.isNull(stageOrder)) {
            throw REExceptionUtils.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
        return stageOrder;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
