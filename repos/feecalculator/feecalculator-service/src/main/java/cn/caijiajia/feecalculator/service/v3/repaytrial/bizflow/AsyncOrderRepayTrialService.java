package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow;

import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.*;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.LogUtil;
import cn.caijiajia.feecalculator.service.v3.repaytrial.BuildIncomeTrialFeign;
import cn.caijiajia.feecalculator.service.v3.repaytrial.RepayTrialBizFlowService;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2021-03-11 10:22
 */
@Slf4j
public class AsyncOrderRepayTrialService implements Runnable{

    private final Logger logger = LoggerFactory.getLogger(AsyncOrderRepayTrialService.class);

    private final RepaymentTrialReqV3 repaymentTrialReqV3;

    private final RepaymentTrialRespV3 standResp;

    private final RepayTrialBizFlowService repayTrialBizFlowService;

    private final Configs configs;

    private String bizSerial = "";

    private boolean ignoreLog;

    private RepaymentTrialRespV3 bizFlowResp;

    public AsyncOrderRepayTrialService(RepaymentTrialReqV3 req, RepaymentTrialRespV3 resp, RepayTrialBizFlowService repayTrialBizFlowService, Configs configs) {
        this.repaymentTrialReqV3 = req;
        this.standResp = resp;
        this.repayTrialBizFlowService = repayTrialBizFlowService;
        this.configs = configs;
    }

    @Override
    public void run() {
        orderBizFlow();
    }

    private void orderBizFlow() {
        try {
            OrderRepayBizFlowContext context = repayTrialBizFlowService.orderRepayTrialContext(repaymentTrialReqV3);
            bizSerial = context.getLogId();
            bizFlowResp = context.getRepaymentTrialRespV3();
            validBizFlowResp(standResp, bizFlowResp);

            if(configs.getSparklingConfigs().isOrderBizFlowRespFlag()) {
                logger.info("bizSerial:{}, orderBizFlowPass{}",bizSerial, JSON.toJSONString(bizFlowResp));
            }
            logger.info("orderBizFlowPass {},  ", bizSerial);
        }catch (Exception e) {
            diffLog(e.getMessage());
            logger.warn(e.getMessage(), e);
        }
    }

    private void diffLog(String errMsg) {
        log.warn("bizSerial:{},orderBizFlowFail:{},ignoreLog:{}", bizSerial, errMsg, ignoreLog);
        LogUtil.logBase64(logger, true, LogUtil.logKey("orderBizFlowFail reqV3", bizSerial), repaymentTrialReqV3);
        LogUtil.logBase64(logger, true, LogUtil.logKey("orderBizFlowFail standResp", bizSerial), standResp);
        LogUtil.logBase64(logger, true, LogUtil.logKey("orderBizFlowFail bizResp", bizSerial), bizFlowResp);
    }

    public void validBizFlowResp(RepaymentTrialRespV3 oldResp, RepaymentTrialRespV3 bizFlowResp) {

        boolean containBill = BuildIncomeTrialFeign.containBill(repaymentTrialReqV3);
        if (containBill) {
            // 订单制接口的账单制入账场景
            BillRepaymentTrialResp billOldResp = orderTransferBillResp(oldResp);
            BillRepaymentTrialResp billBizFlowResp = orderTransferBillResp(bizFlowResp);
            new AsyncBillRepayTrialService(repaymentTrialReqV3,billOldResp,billBizFlowResp, configs, bizSerial).validBizFlowResp(oldResp, bizFlowResp);
            return;
        }
        // 判断本次还款是否已入账
        int oldAmt = getPreLeftAmtByResp(oldResp);
        int bizAmt = getPreLeftAmtByResp(bizFlowResp);
        if (oldAmt != bizAmt) {
            ignoreLog = true;
            diffLog(ErrorCode.BIZFLOW_ORDER_PLAN_PRINCAL_ERR.getValue());
            return;
        }

        if(oldResp.getOrderResultMap().size() != bizFlowResp.getOrderResultMap().size()){
            diffLog( ErrorCode.BIZFLOW_ORDER_RESP_SIZE_ERR.getValue());
        }

        if (oldResp.getRepaymentDetailByDeducts().size() != bizFlowResp.getRepaymentDetailByDeducts().size()) {
            diffLog( ErrorCode.BIZFLOW_DEDUCT_RESP_ERR.getValue());
        }

        //扣款单总入账金额验证
        Integer oldDeductRepayAmount = oldResp.getRepaymentDetailByDeducts().stream()
                .map(RepaymentDetailByDeduct::getRepaymentOrderInfos)
                .flatMap(Collection::stream)
                .map(IncomeOrderTrialFeign::getRepayAmount)
                .reduce(0,Integer::sum);
        Integer bizDeductRepayAmount = bizFlowResp.getRepaymentDetailByDeducts().stream()
                .map(RepaymentDetailByDeduct::getRepaymentOrderInfos)
                .flatMap(Collection::stream)
                .map(IncomeOrderTrialFeign::getRepayAmount)
                .reduce(0,Integer::sum);
        if(amountError(oldDeductRepayAmount, bizDeductRepayAmount)) {
            diffLog( ErrorCode.BIZFLOW_DEDUCT_SUM_REPAY_AMOUNR_ERR.getValue());
        }

        //订单结果总入账金额验证
        Integer oldOrderRepayAmount = oldResp.getOrderResultMap().values().stream().map(RepaymentOrderResult::getRepayAmount).reduce(0,Integer::sum);
        Integer bizOrderRepayAmount = bizFlowResp.getOrderResultMap().values().stream().map(RepaymentOrderResult::getRepayAmount).reduce(0,Integer::sum);
        if(amountError(oldOrderRepayAmount, bizOrderRepayAmount)) {
            diffLog( ErrorCode.BIZFLOW_ORDER_SUM_REPAY_AMOUNR_ERR.getValue());
        }

        for (int i = 0; i < oldResp.getRepaymentDetailByDeducts().size(); i ++) {
            boolean single = oldResp.getRepaymentDetailByDeducts().size() == 1;
            boolean flag = ignoreLog;
            if (!single) {
                ignoreLog = true;
            }
            validDeductDetail(bizFlowResp.getRepaymentDetailByDeducts().get(i), oldResp.getRepaymentDetailByDeducts().get(i), single);
            validSumDeductDetail(bizFlowResp.getRepaymentDetailByDeducts().get(i), oldResp.getRepaymentDetailByDeducts().get(i), single);
            ignoreLog = flag;
        }

        oldResp.getOrderResultMap().forEach((key, standOrderResult) -> {
            RepaymentOrderResult bizFlowOrderResult = bizFlowResp.getOrderResultMap().get(key);
            if(bizFlowOrderResult == null) {
                return;
            }
            //明细结果校验
            validOrderResult(standOrderResult, bizFlowOrderResult);
            //汇总结果校验
            validSumOrderResult(standOrderResult, bizFlowOrderResult);
        });
    }

    private BillRepaymentTrialResp orderTransferBillResp(RepaymentTrialRespV3 oldResp) {
        return BillRepaymentTrialResp.builder()
                .couponRepaymentTrialResps(
                        Lists.newArrayList(CouponRepaymentTrialResp.builder().repaymentTrialRespV3(oldResp).build())
                ).build();
    }

    static int getPreLeftAmtByResp(RepaymentTrialRespV3 oldResp) {
        return oldResp.getOrderResultMap().values().stream()
                .mapToInt(repaymentOrderResult -> repaymentOrderResult.getRepaymentPlanResults().stream()
                        .mapToInt(e1 -> e1.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT).getPreLeftValue())
                        .sum())
                .sum();
    }

    private void validOrderResult(RepaymentOrderResult standOrderResult, RepaymentOrderResult bizFlowOrderResult) {

        //订单汇总结清类型校验
        if(!standOrderResult.getEarlySettleType().equals(bizFlowOrderResult.getEarlySettleType())) {
            LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:orderNo:"+standOrderResult.getOrderNo(), bizSerial), standOrderResult, bizFlowOrderResult);
            diffLog(ErrorCode.BIZFLOW_ORDER_SETTLE_TYPE_ERR.getValue());
        }

        //订单汇总信息校验
        if(amountError(standOrderResult.getRepayAmount(),bizFlowOrderResult.getRepayAmount())
                || standOrderResult.getRepaymentPlanResults().size() != bizFlowOrderResult.getRepaymentPlanResults().size()) {
            LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:orderNo:"+standOrderResult.getOrderNo(), bizSerial), standOrderResult, bizFlowOrderResult);
            diffLog(ErrorCode.BIZFLOW_ORDER_RESP_ERR.getValue());
        }

        for(int i = 0; i < standOrderResult.getRepaymentPlanResults().size(); i ++) {
            RepaymentPlanResult standPlanResult = standOrderResult.getRepaymentPlanResults().get(i);
            RepaymentPlanResult bizFlowPlanResult = bizFlowOrderResult.getRepaymentPlanResults().get(i);

            if(!standPlanResult.getStagePlanNo().equals(bizFlowPlanResult.getStagePlanNo())
                    || amountError(standPlanResult.getRepayAmount(),bizFlowPlanResult.getRepayAmount())
                    || !standPlanResult.getPlanStatus().equals(bizFlowPlanResult.getPlanStatus())
                    || standPlanResult.getAdjustAmountInfoBo().size() != bizFlowPlanResult.getAdjustAmountInfoBo().size()) {

                LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:RepaymentPlanResults:stagePlanNo:"+standPlanResult.getStagePlanNo(), bizSerial), standOrderResult, bizFlowOrderResult);
                diffLog(ErrorCode.BIZFLOW_ORDER_PLAN_ERR.getValue());
            }

            //校验具体的成分
            for (Map.Entry<ComponentsEnum, AdjustAmountInfoBo> entry : standPlanResult.getAdjustAmountInfoBo().entrySet()) {
                ComponentsEnum component = entry.getKey();
                if (!component.equals(ComponentsEnum.AMOUNT)) {
                    AdjustAmountInfoBo standComponent = standPlanResult.getAdjustAmountInfoBo().get(component);
                    AdjustAmountInfoBo bizFlowComponent = bizFlowPlanResult.getAdjustAmountInfoBo().get(component);

                    if(standComponent == null || bizFlowComponent == null){
                        LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:RepaymentPlanResults:Component:"+component+",stagePlanNo:"+standPlanResult.getStagePlanNo(), bizSerial), standOrderResult, bizFlowOrderResult);
                        diffLog(ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_DEDACT_ERR.getValue());
                        continue;
                    }

                    if(amountError(standComponent.getChangeValue(),bizFlowComponent.getChangeValue())
                            || amountError(standComponent.getChangeLeftValue(),bizFlowComponent.getChangeLeftValue())
                            || amountError(standComponent.getChangeLeftValue(),bizFlowComponent.getChangeLeftValue())
                            || amountError(standComponent.getRepayCouponDownValue(),bizFlowComponent.getRepayCouponDownValue())
                            || amountError(standComponent.getReduceValue(),bizFlowComponent.getReduceValue())
                            || amountError(standComponent.getRepayValue(),bizFlowComponent.getRepayValue())) {

                        LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult:RepaymentPlanResults:Component:"+component+",stagePlanNo:"+standPlanResult.getStagePlanNo(), bizSerial), standOrderResult, bizFlowOrderResult);
                        diffLog(ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_ERR.getValue());
                    }
                }
            }

        }
    }

    private void validDeductDetail(RepaymentDetailByDeduct bizFlowDetail, RepaymentDetailByDeduct standDetail,boolean single) {
        if (!single) {
            ignoreLog = true;
        }

        //试算订单量校验
        if(standDetail.getRepaymentOrderInfos().size() != bizFlowDetail.getRepaymentOrderInfos().size()) {
            diffLog(ErrorCode.BIZFLOW_DEDUCT_DETAIL_ORDER_COUNT_ERR.getValue());
        }

        Map<String, IncomeOrderTrialFeign> orderMap = bizFlowDetail.getRepaymentOrderInfos()
                .stream()
                .collect(Collectors.toMap(IncomeOrderTrialFeign::getBillNo, Function.identity()));

        for (int i = 0; i < standDetail.getRepaymentOrderInfos().size(); i ++) {
            IncomeOrderTrialFeign standOrder = standDetail.getRepaymentOrderInfos().get(i);
            validDeductOrder(orderMap.get(standOrder.getBillNo()), standOrder,single);
        }
        ignoreLog = false;
    }


    /**
     * 订单结果汇总验证
     * @param standOrderResult
     * @param bizFlowOrderResult
     */
    private void validSumOrderResult(RepaymentOrderResult standOrderResult, RepaymentOrderResult bizFlowOrderResult) {

        for(int i = 0; i < standOrderResult.getRepaymentPlanResults().size(); i ++) {
            RepaymentPlanResult standPlanResult = standOrderResult.getRepaymentPlanResults().get(i);
            RepaymentPlanResult bizFlowPlanResult = bizFlowOrderResult.getRepaymentPlanResults().get(i);

            if(!standPlanResult.getStagePlanNo().equals(bizFlowPlanResult.getStagePlanNo())
                    || amountError(standPlanResult.getAmount(),bizFlowPlanResult.getAmount())
                    || amountError(standPlanResult.getLeftAmount(),bizFlowPlanResult.getLeftAmount())) {

                LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult.SUM:RepaymentPlanResults:stagePlanNo:"+standPlanResult.getStagePlanNo(), bizSerial), standOrderResult, bizFlowOrderResult);
                diffLog(ErrorCode.BIZFLOW_ORDER_SUM_REPAY_AMOUNT_ERR.getValue());
            }

            AdjustAmountInfoBo standAmount = standPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT);
            AdjustAmountInfoBo bizFlowAmount = bizFlowPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT);

            if(amountError(standAmount.getChangeValue() ,bizFlowAmount.getChangeValue())
                    || amountError(standAmount.getChangeLeftValue() ,bizFlowAmount.getChangeLeftValue())
                    || amountError(standAmount.getRepayCouponDownValue() ,bizFlowAmount.getRepayCouponDownValue())
                    || amountError(standAmount.getReduceValue(),bizFlowAmount.getReduceValue())
                    || amountError(standAmount.getRepayValue() ,bizFlowAmount.getRepayValue())) {

                LogUtil.logBase64(logger, true, LogUtil.logKey("validOrderResult.SUM:RepaymentPlanResults:Component:AMOUNT,stagePlanNo:"+standPlanResult.getStagePlanNo(), bizSerial), standOrderResult, bizFlowOrderResult);
                diffLog(ErrorCode.BIZFLOW_ORDER_SUM_PLAN_COMP_ERR.getValue());
            }
        }
    }

    /**
     * 扣款单明细汇总验证
     * @param bizFlowDetail
     * @param standDetail
     * @param single
     */
    private void validSumDeductDetail(RepaymentDetailByDeduct bizFlowDetail, RepaymentDetailByDeduct standDetail,boolean single) {
        // 多扣款单时，忽略明细校验
        if (!single) {
            ignoreLog = true;
        }
        Map<String, IncomeOrderTrialFeign> orderMap = bizFlowDetail.getRepaymentOrderInfos()
                .stream()
                .collect(Collectors.toMap(IncomeOrderTrialFeign::getBillNo, Function.identity()));

        for (int i = 0; i < standDetail.getRepaymentOrderInfos().size(); i ++) {
            IncomeOrderTrialFeign standOrder = standDetail.getRepaymentOrderInfos().get(i);
            validSumDeductOrder(orderMap.get(standOrder.getBillNo()), standOrder,single);
        }
        ignoreLog = false;
    }

    private void validDeductOrder(IncomeOrderTrialFeign bizFlowOrder, IncomeOrderTrialFeign standOrder,boolean single) {
        boolean flag = ignoreLog;
        if (!standOrder.getBillNo().equals(bizFlowOrder.getBillNo())) {
            ignoreLog = false;
            LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder:orderNo:"+standOrder.getBillNo(), bizSerial), standOrder, bizFlowOrder);
            diffLog(ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getValue());
            ignoreLog = flag;
            return;
        }
        if (amountError(standOrder.getRepayAmount(), bizFlowOrder.getRepayAmount())) {
            ignoreLog = false;
            LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder:orderNo:" + standOrder.getBillNo(), bizSerial), standOrder, bizFlowOrder);
            diffLog(ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getValue());
            ignoreLog = flag;
        }
        if(single) {
            if(amountError(standOrder.getEarlySettleAmount(),bizFlowOrder.getEarlySettleAmount())) {
                LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder:earlySettleAmount:orderNo:"+standOrder.getBillNo(), bizSerial), standOrder, bizFlowOrder);
                diffLog(ErrorCode.BIZFLOW_DEDUCT_ORDER_EARLY_SETTLE_ERR.getValue());
            }
        }

        for (int i = 0; i < standOrder.getIncomePlanTrialList().size(); i ++) {
            IncomePlanTrialFeign standPlan = standOrder.getIncomePlanTrialList().get(i);
            IncomePlanTrialFeign bizFlowPlan = bizFlowOrder.getIncomePlanTrialList().stream()
                    .filter(it->it.getTermId().equals(standPlan.getTermId())).findFirst().orElse(null);
            if(bizFlowPlan == null){
                diffLog(ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getValue());
                continue;
            }

            if (amountError(standPlan.getRepayAmount(),bizFlowPlan.getRepayAmount())) {
                ignoreLog = false;
                LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder:incomePlanTrialList:stagePlanNo:"+standPlan.getTermId(), bizSerial), standOrder, bizFlowOrder);
                diffLog(ErrorCode.BIZFLOW_DEDUCT_PLAN_ERR.getValue());
                ignoreLog = flag;
            }

            if(single) {
                //校验具体的成分
                for (Map.Entry<String, AdjustAmountInfoBoFeign> entry : standPlan.getAdjustAmountInfoMap().entrySet()) {
                    String component = entry.getKey();
                    if (!component.equals(ComponentsEnum.AMOUNT.name())) {
                        AdjustAmountInfoBoFeign standAmount = standPlan.getAdjustAmountInfoMap().get(component);
                        if(standAmount != null) {
                            validateSingleComponent(standPlan.getAdjustAmountInfoMap().get(component),
                                    bizFlowPlan.getAdjustAmountInfoMap().get(component), standPlan.getTermId(), component, standOrder, bizFlowOrder);
                        }
                    }
                }
            }
        }
    }


    private void validSumDeductOrder(IncomeOrderTrialFeign bizFlowOrder, IncomeOrderTrialFeign standOrder,boolean single) {
        if (single) {
            if (!standOrder.getBillNo().equals(bizFlowOrder.getBillNo())
                    || amountError(standOrder.getAmount(), bizFlowOrder.getAmount())
                    || amountError(standOrder.getLeftAmount(), bizFlowOrder.getLeftAmount())) {
                LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder.SUM:orderNo:" + standOrder.getBillNo(), bizSerial), standOrder, bizFlowOrder);
                diffLog(ErrorCode.BIZFLOW_DEDUCT_SUM_ORDER_ERR.getValue());
            }
        }

        for (int i = 0; i < standOrder.getIncomePlanTrialList().size(); i ++) {
            IncomePlanTrialFeign standPlan = standOrder.getIncomePlanTrialList().get(i);
            IncomePlanTrialFeign bizFlowPlan = bizFlowOrder.getIncomePlanTrialList().stream()
                .filter(it->it.getTermId().equals(standPlan.getTermId())).findFirst().orElse(null);
            if(bizFlowPlan == null){
                continue;
            }

            if (!standPlan.getTermId().equals(bizFlowPlan.getTermId())
                    || amountError(standPlan.getAmount(),bizFlowPlan.getAmount())
                    || amountError(standPlan.getLeftAmount(),bizFlowPlan.getLeftAmount())) {

                LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder.SUM:incomePlanTrialList:stagePlanNo:"+standPlan.getTermId(), bizSerial), standOrder, bizFlowOrder);
                diffLog(ErrorCode.BIZFLOW_DEDUCT_SUM_PLAN_ERR.getValue());
            }

            AdjustAmountInfoBoFeign standAmount = standPlan.getAdjustAmountInfoMap().get(ComponentsEnum.AMOUNT.name());
            AdjustAmountInfoBoFeign bizFlowAmount = bizFlowPlan.getAdjustAmountInfoMap().get(ComponentsEnum.AMOUNT.name());
            if(amountError(standAmount.getChangeValue(),bizFlowAmount.getChangeValue())
                    || amountError(standAmount.getChangeLeftValue(),bizFlowAmount.getChangeLeftValue())
                    || amountError(standAmount.getChangeLeftValue(),bizFlowAmount.getChangeLeftValue())
                    || amountError(standAmount.getRepayCouponDownValue(),bizFlowAmount.getRepayCouponDownValue())
                    || amountError(standAmount.getReduceValue(),bizFlowAmount.getReduceValue())
                    || amountError(standAmount.getRepayValue(),bizFlowAmount.getRepayValue())) {
                LogUtil.logBase64(logger, true, LogUtil.logKey("validDeductOrder.SUM:incomePlanTrialList:stagePlanNo:"+standPlan.getTermId(), bizSerial), standOrder, bizFlowOrder);
                diffLog(ErrorCode.BIZFLOW_DEDUCT_SUM_PLAN_COMP_ERR.getValue());
            }
        }
    }

    private void validateSingleComponent(AdjustAmountInfoBoFeign standAmount,AdjustAmountInfoBoFeign bizFlowAmount,String stagePlanNo,
                                         String component,IncomeOrderTrialFeign standOrder,IncomeOrderTrialFeign bizFlowOrder){

        if(amountError(standAmount.getChangeValue(),bizFlowAmount.getChangeValue())
            || amountError(standAmount.getChangeLeftValue(),bizFlowAmount.getChangeLeftValue())
            || amountError(standAmount.getChangeLeftValue(),bizFlowAmount.getChangeLeftValue())
            || amountError(standAmount.getRepayCouponDownValue(),bizFlowAmount.getRepayCouponDownValue())
            || amountError(standAmount.getReduceValue(),bizFlowAmount.getReduceValue())
            || amountError(standAmount.getRepayValue(),bizFlowAmount.getRepayValue())) {

            int difValue = Math.abs(standAmount.getRepayValue() - bizFlowAmount.getRepayValue());
            if(component.equals(ComponentsEnum.EARLY_SETTLE_FEE.name()) && difValue > configs.getSparklingConfigs().getRepayGap()){
                LogUtil.logBase64(logger, true, LogUtil.logKey("validateSingleComponent:EARLY_SETTLE_FEE:difValue:"+difValue+",stagePlanNo:"+stagePlanNo, bizSerial), standOrder, bizFlowOrder);
                diffLog(ErrorCode.BIZFLOW_DEDUCT_PLAN_SETTLE_ERR.getValue());
            } else {
                LogUtil.logBase64(logger, true, LogUtil.logKey("validateSingleComponent:Component:"+component+",stagePlanNo:"+stagePlanNo, bizSerial), standOrder, bizFlowOrder);
            }
            diffLog(ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_ERR.getValue());
        }
    }

    private boolean amountError(int left, int right) {
        return Math.abs(left - right) > configs.getSparklingConfigs().getRepayGap();
    }

}
