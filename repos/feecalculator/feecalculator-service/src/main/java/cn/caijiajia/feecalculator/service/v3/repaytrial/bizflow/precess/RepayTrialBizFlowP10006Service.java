package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialRespV2;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentPlanResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v2.repaytrial.RepaymentTrialService;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 依赖试算结果计算退款金额
 */
@Slf4j
@Service("P10006")
public class RepayTrialBizFlowP10006Service extends BaseOrderRepayTrialBizFlowProcess {

    @Autowired
    private RepaymentTrialService repaymentTrialService;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    public String getName() {
        return "P10006-订单制计算退款挡板相关数据";
    }

    @Override
    protected ProcessResult process(OrderRepayBizFlowContext repayBizFlowContext) {
        long stTim = System.currentTimeMillis();
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayBizFlowContext.getRepaymentTrialRespV3();
        BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getRepaymentTrialBo();
        Map<String, RepaymentOrderResult> orderResultMap = repaymentTrialRespV3.getOrderResultMap();

        calcRefundAmt(repaymentTrialBo, orderResultMap, false);

        //bizflow耗时监控
        logMonitorService.bizflowLogMonitor(LogMonitorKeyEnum.REPAY_TRIAL_BIZFLOW_TIME_CONSUME, "P10006-订单制计算退款挡板相关数据", stTim);

        return createSuccessProcessResult();
    }

    public void calcRefundAmt(BizFlowRepaymentTrialBo repaymentTrialBo, Map<String, RepaymentOrderResult> orderResultMap,boolean isBill) {
        try {
            //构建退款请求
            RefundTrialReqV2 refundTrialReqV2 = buildRefundTrialReq(repaymentTrialBo, orderResultMap, isBill);
            if(CollectionUtil.isNotEmpty(refundTrialReqV2.getRepayStageOrders())) {
                RefundTrialRespV2 refundTrialResp = repaymentTrialService.refundTrial(refundTrialReqV2);
                refundTrialResp.getOrderRespList().forEach(refundOrder->{
                    RepaymentOrderResult orderResult = orderResultMap.get(refundOrder.getOrderNo());
                    if(orderResult != null) {
                        orderResult.setRefundAmount(refundOrder.getRefundAmount());
                        orderResult.setOrderLimitAmt(refundOrder.getMaxLimitAmt());
                        orderResult.setOrderSettleRate(refundOrder.getOrderSettleRate());
                    }
                });
            }
        } catch (Exception e) {
            log.error("【还款试算V3】计算退款挡板相关数据：", e);
        }
    }

    /**
     * 还款试算V3接口bizflow流程构建退款试算请求
     * @param orderResults 订单试算结果 - 获取还款试算订单信息
     * @param isBill
     * @return
     */
    public RefundTrialReqV2 buildRefundTrialReq(BizFlowRepaymentTrialBo repaymentTrialBo, Map<String, RepaymentOrderResult> orderResults, boolean isBill) {
        //订单列表 - 获取原始订单信息
        List<OrderInfoBo> orderList = repaymentTrialBo.getOrderList();
        Date repayDate = repaymentTrialBo.getRepayDate();
        RefundTrialReqV2 refundTrialReqV2 = new RefundTrialReqV2();
        List<RefundTrialOrderV2> repayStageOrders = new ArrayList<>();
        Map<String, OrderInfoBo> orderInfoBoMap = orderList.stream().collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity()));

        for(Map.Entry<String, RepaymentOrderResult> orderResult : orderResults.entrySet()) {
            RepaymentOrderResult result = orderResult.getValue();
            RefundTrialOrderV2 refundTrialOrderV2 = new RefundTrialOrderV2();
            OrderInfoBo orderInfoBo = orderInfoBoMap.get(result.getOrderNo());
            List<RepayStagePlanBo> originalStagePlans = new ArrayList<>();

            //全部结清订单才计算refundAmt
            boolean isAllPayOffFlag = getAllPayOffFlag(result.getRepaymentPlanResults(), orderInfoBo);
            if(isAllPayOffFlag){
                //1.基于原始分期信息构建所有分期明细
                orderInfoBo.getOriginalStagePlanList().forEach(original->{
                    RepayStagePlanBo repayStagePlanBo = new RepayStagePlanBo();
                    repayStagePlanBo.setStageNo(original.getStageNo());
                    repayStagePlanBo.setStagePlanNo(original.getStagePlanNo());
                    repayStagePlanBo.setRepaidAt(getRepaidAt(original.getRepaidAt(), repayDate));
                    repayStagePlanBo.setRepaymentDate(original.getRepaymentDate());
                    buildComponentAmount(original.getAdjustAmountInfoBo(), repayStagePlanBo);
                    originalStagePlans.add(repayStagePlanBo);
                });

                Map<String, RepayStagePlanBo> stagePlanBoMap = originalStagePlans.stream().collect(Collectors.toMap(RepayStagePlanBo::getStagePlanNo,Function.identity()));
                //2.基于试算结果覆盖最新试算后金额
                result.getRepaymentPlanResults().stream().forEach(trialPlan->{
                    RepayStagePlanBo repayStagePlanBo = stagePlanBoMap.get(trialPlan.getStagePlanNo());
                    Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = trialPlan.getAdjustAmountInfoBo();
                    buildComponentAmount(adjustAmountInfoBoMap, repayStagePlanBo);
                    stagePlanBoMap.put(trialPlan.getStagePlanNo(), repayStagePlanBo);
                });
                refundTrialOrderV2.setOriginalStagePlans(new ArrayList<>(stagePlanBoMap.values()));

                refundTrialOrderV2.setSettleConfigs(orderInfoBo.getSettleConfigs());
                refundTrialOrderV2.setCalculatorVersion(orderInfoBo.getCalculatorVersion());
                refundTrialOrderV2.setAnnualFeeRate(orderInfoBo.getAnnualFeeRate());
                refundTrialOrderV2.setBank(orderInfoBo.getBank());
                refundTrialOrderV2.setAssetId(orderInfoBo.getAssetId());
                refundTrialOrderV2.setFirstInterestDate(orderInfoBo.getFirstInterestDate());
                refundTrialOrderV2.setIsBill(isBill);
                refundTrialOrderV2.setOrderNo(orderInfoBo.getOrderNo());
                refundTrialOrderV2.setPrincipal(orderInfoBo.getPrincipal());
                refundTrialOrderV2.setProductCd(orderInfoBo.getProductCd());
                refundTrialOrderV2.setRepayDate(repayDate);
                refundTrialOrderV2.setTotalStage(orderInfoBo.getTotalStage());
                repayStageOrders.add(refundTrialOrderV2);
            }
        }
        refundTrialReqV2.setRepayStageOrders(repayStageOrders);
        return refundTrialReqV2;
    }

    /**
     * 订单是否全结清标示
     * 判断条件：1.是否包含最后一期 2.是否结清
     * @param repaymentPlanResults 当前还款试算的分期（可能不包含最后一期，需判断）
     * @return
     */
    private boolean getAllPayOffFlag(List<RepaymentPlanResult> repaymentPlanResults, OrderInfoBo orderInfoBo){
        //最后一期
        StagePlanInfoBo lastPlan = orderInfoBo.getOriginalStagePlanList().get(orderInfoBo.getTotalStage() - 1);

        //还款的分期
        List<Integer> repayStageNos = repaymentPlanResults
                .stream()
                .map(RepaymentPlanResult::getStageNo)
                .collect(Collectors.toList());

        //还款分期包含最后一期
        if (!repayStageNos.contains(lastPlan.getStageNo())) {
            return false;
        }

        //是否还有剩余金额未还清
        int leftAmount = repaymentPlanResults.stream().mapToInt(RepaymentPlanResult::getLeftAmount).reduce(0,Integer::sum);
        if(leftAmount == 0) {
            return true;
        }
        return false;
    }

    /**
     * 获取结清时间
     * repaidAt为空 - 结清时间取当前时间
     * @param repaidAt - 原始分期列表中的结清时间
     * @param nowDate - 当前时间
     * @return
     */
    private Date getRepaidAt(Date repaidAt, Date nowDate) {
        if(repaidAt == null) {
            return nowDate;
        }
        return repaidAt;
    }

    /**
     * 各成分金额赋值
     * @param adjustAmountInfoBo
     * @param repayStagePlanBo
     */
    private void buildComponentAmount(Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo,
                                      RepayStagePlanBo repayStagePlanBo) {
        if(adjustAmountInfoBo == null) {
            return ;
        }
        repayStagePlanBo.setPrincipal(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.PRINCIPAL)));
        repayStagePlanBo.setLeftPrincipal(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.PRINCIPAL)));
        repayStagePlanBo.setFee(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.FEE)));
        repayStagePlanBo.setLeftFee(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.FEE)));
        repayStagePlanBo.setWarrantyFee(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE)));
        repayStagePlanBo.setLeftWarrantyFee(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.WARRANTY_FEE)));
        repayStagePlanBo.setAmcFee(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.AMC_FEE)));
        repayStagePlanBo.setLeftAmcFee(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.AMC_FEE)));
        repayStagePlanBo.setInterest(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.INTEREST)));
        repayStagePlanBo.setLeftInterest(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.INTEREST)));
        repayStagePlanBo.setLateFee(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.LATE_FEE)));
        repayStagePlanBo.setLeftLateFee(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.LATE_FEE)));
        repayStagePlanBo.setPrepaymentFee(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.EARLY_SETTLE_FEE)));
        repayStagePlanBo.setLeftPrepaymentFee(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.EARLY_SETTLE_FEE)));
        repayStagePlanBo.setCompoundInterest(getComponentAmount(adjustAmountInfoBo.get(ComponentsEnum.COMPOUND_INTEREST)));
        repayStagePlanBo.setLeftCompoundInterest(getComponentLeftAmount(adjustAmountInfoBo.get(ComponentsEnum.COMPOUND_INTEREST)));
        //AMOUNT金额由各成分汇总
        repayStagePlanBo.setAmount(repayStagePlanBo.getPrincipal()+repayStagePlanBo.getFee()+repayStagePlanBo.getWarrantyFee()+
                repayStagePlanBo.getAmcFee()+
                repayStagePlanBo.getInterest()+repayStagePlanBo.getLateFee()+repayStagePlanBo.getPrepaymentFee()+repayStagePlanBo.getCompoundInterest());
        repayStagePlanBo.setLeftAmount(repayStagePlanBo.getLeftPrincipal()+repayStagePlanBo.getLeftFee()+repayStagePlanBo.getLeftWarrantyFee()+
                repayStagePlanBo.getLeftAmcFee()+
                repayStagePlanBo.getLeftInterest()+repayStagePlanBo.getLeftLateFee()+repayStagePlanBo.getLeftPrepaymentFee()+repayStagePlanBo.getLeftCompoundInterest());
    }

    /**
     * 获取成分的应还金额
     * @param adjustAmountInfoBo
     * @return
     */
    private Integer getComponentAmount(AdjustAmountInfoBo adjustAmountInfoBo) {
        if(adjustAmountInfoBo != null) {
            return adjustAmountInfoBo.getPostValue();
        }
        return 0;
    }

    /**
     * 获取成分的未还金额
     * @param adjustAmountInfoBo
     * @return
     */
    private Integer getComponentLeftAmount(AdjustAmountInfoBo adjustAmountInfoBo) {
        if(adjustAmountInfoBo != null) {
            return adjustAmountInfoBo.getPostLeftValue();
        }
        return 0;
    }
}
