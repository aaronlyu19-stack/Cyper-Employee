package cn.caijiajia.feecalculator.service.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.context.RepaymentTrialContext;
import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v2.bo.RepaySplitDetail;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.*;
import cn.caijiajia.feecalculator.service.process.AbstractRepayBizFlowService;
import cn.caijiajia.feecalculator.service.v2.repaytrial.RepaymentTrialService;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 依赖试算结果计算退款金额
 */
@Slf4j
@Service("P010040")
public class RepaymentTrialBizFlowP010040Service extends AbstractRepayBizFlowService {

    @Autowired
    private RepaymentTrialService repaymentTrialService;

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.P010040;
    }

    @Override
    public ProcessResult process(RepaymentTrialContext repayContext) {
        RepaymentTrialRespV2 repaymentTrialRespV2 = BeanCopyUtil.depthCopy(repayContext.getResp(), RepaymentTrialRespV2.class);
        List<RepaySplitDetail> repaySplitDetails = repaymentTrialRespV2.getRepaySplitDetails();
        List<RepayTrialOrderV2> repayTrialOrderV2s = repayContext.getRepayTrialOrderV2s();
        RepaymentTrialReq repaymentTrialReq = repayContext.getRepaymentTrialReq();
        Date repayDate = repaymentTrialReq.getRepayDate();

        try {
            for (RepaySplitDetail repaySplitDetail : repaySplitDetails) {
                List<RepayTrialOrderResp> repayTrialOrderResps = repaySplitDetail.getRepayTrialOrderResps();
                RefundTrialReqV2 refundTrialReqV2 = buildRefundTrialReq(repayTrialOrderV2s, repayTrialOrderResps, repayDate);
                if(CollectionUtil.isNotEmpty(refundTrialReqV2.getRepayStageOrders())) {
                    RefundTrialRespV2 refundTrialResp = repaymentTrialService.refundTrial(refundTrialReqV2);
                    Map<String, RefundTrialOrderResp> orderResultMap = refundTrialResp.getOrderRespList().stream().collect(Collectors.toMap(RefundTrialOrderResp::getOrderNo, Function.identity()));
                    repayTrialOrderResps.forEach(repayTrialOrderResp -> {
                        RefundTrialOrderResp refundTrialOrderResp = orderResultMap.get(repayTrialOrderResp.getStageOrderNo());
                        if(refundTrialOrderResp != null) {
                            repayTrialOrderResp.setRefundAmount(refundTrialOrderResp.getRefundAmount());
                        }
                    });
                }
            }
        } catch (Exception e) {
            log.error("【还款试算V2】P010040-计算退款金额节点异常,请求:repayTrialOrderV2s:{},repaySplitDetails:{},repayDate:{}", JSON.toJSONString(repayTrialOrderV2s), JSON.toJSONString(repaySplitDetails), JSON.toJSONString(repayDate));
        }

        return createSuccessProcessResult();
    }

    /**
     * 还款试算V2接口bizflow流程构建退款试算请求
     * @param orderList
     * @param repayTrialOrderResps
     * @param repayDate
     * @return
     */
    public RefundTrialReqV2 buildRefundTrialReq(List<RepayTrialOrderV2> orderList,
                                                List<RepayTrialOrderResp> repayTrialOrderResps, Date repayDate) {
        RefundTrialReqV2 refundTrialReqV2 = new RefundTrialReqV2();
        List<RefundTrialOrderV2> repayStageOrders = new ArrayList<>();
        Map<String, RepayTrialOrderV2> orderInfoBoMap = orderList.stream().collect(Collectors.toMap(RepayTrialOrderV2::getOrderNo, Function.identity()));
        for(RepayTrialOrderResp result : repayTrialOrderResps) {
            //只有全结清订单才计算refundAmt
            if(result.getIsAllPlanPayOff() != null && result.getIsAllPlanPayOff()){
                RefundTrialOrderV2 refundTrialOrderV2 = new RefundTrialOrderV2();
                RepayTrialOrderV2 orderInfoBo = orderInfoBoMap.get(result.getStageOrderNo());
                List<RepayStagePlanBo> originalStagePlans = new ArrayList<>();

                //1.基于原始分期信息构建所有分期明细
                orderInfoBo.getOriginalStagePlans().forEach(original->{
                    RepayStagePlanBo repayStagePlanBo = new RepayStagePlanBo();
                    repayStagePlanBo.setStageNo(original.getStageNo());
                    repayStagePlanBo.setStagePlanNo(original.getStagePlanNo());
                    repayStagePlanBo.setRepaidAt(getRepaidAt(original.getRepaidAt(), repayDate));
                    repayStagePlanBo.setRepaymentDate(original.getRepaymentDate());
                    buildComponentAmount(original, repayStagePlanBo);
                    originalStagePlans.add(repayStagePlanBo);
                });

                Map<String, RepayStagePlanBo> stagePlanBoMap = originalStagePlans.stream().collect(Collectors.toMap(RepayStagePlanBo::getStagePlanNo,Function.identity()));
                //2.基于试算结果覆盖最新试算后金额
                result.getRepayTrialPlanRespList().stream().forEach(trialPlan->{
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
                refundTrialOrderV2.setIsBill(false);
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
     * 获取结清时间
     * repaidAt为空 - 结清时间取当前时间
     * @param repaidAt - 原始分期列表中的结清时间
     * @param repayDate - 当前时间
     * @return
     */
    private Date getRepaidAt(Date repaidAt, Date repayDate) {
        if(repaidAt == null) {
            return repayDate;
        }
        return repaidAt;
    }

    /**
     * 各成分金额赋值
     * @param orginStagePlan
     * @param repayStagePlanBo
     */
    private void buildComponentAmount(RepayStagePlanBo orginStagePlan,
                                      RepayStagePlanBo repayStagePlanBo) {
        if(orginStagePlan == null) {
            return ;
        }
        repayStagePlanBo.setPrincipal(getComponentAmount(orginStagePlan.getPrincipal()));
        repayStagePlanBo.setLeftPrincipal(getComponentAmount(orginStagePlan.getLeftPrincipal()));
        repayStagePlanBo.setFee(getComponentAmount(orginStagePlan.getFee()));
        repayStagePlanBo.setLeftFee(getComponentAmount(orginStagePlan.getLeftFee()));
        repayStagePlanBo.setWarrantyFee(getComponentAmount(orginStagePlan.getWarrantyFee()));
        repayStagePlanBo.setLeftWarrantyFee(getComponentAmount(orginStagePlan.getLeftWarrantyFee()));
        repayStagePlanBo.setAmcFee(getComponentAmount(orginStagePlan.getAmcFee()));
        repayStagePlanBo.setLeftAmcFee(getComponentAmount(orginStagePlan.getLeftAmcFee()));
        repayStagePlanBo.setInterest(getComponentAmount(orginStagePlan.getInterest()));
        repayStagePlanBo.setLeftInterest(getComponentAmount(orginStagePlan.getLeftInterest()));
        repayStagePlanBo.setLateFee(getComponentAmount(orginStagePlan.getLeftLateFee()));
        repayStagePlanBo.setLeftLateFee(getComponentAmount(orginStagePlan.getLeftLateFee()));
        repayStagePlanBo.setPrepaymentFee(getComponentAmount(orginStagePlan.getPrepaymentFee()));
        repayStagePlanBo.setLeftPrepaymentFee(getComponentAmount(orginStagePlan.getLeftPrepaymentFee()));
        repayStagePlanBo.setCompoundInterest(getComponentAmount(orginStagePlan.getCompoundInterest()));
        repayStagePlanBo.setLeftCompoundInterest(getComponentAmount(orginStagePlan.getLeftCompoundInterest()));
        //AMOUNT金额由各成分汇总
        repayStagePlanBo.setAmount(repayStagePlanBo.getPrincipal()+repayStagePlanBo.getFee()+repayStagePlanBo.getWarrantyFee()+
                repayStagePlanBo.getAmcFee()+
                repayStagePlanBo.getInterest()+repayStagePlanBo.getLateFee()+repayStagePlanBo.getPrepaymentFee()+repayStagePlanBo.getCompoundInterest());
        repayStagePlanBo.setLeftAmount(repayStagePlanBo.getLeftPrincipal()+repayStagePlanBo.getLeftFee()+repayStagePlanBo.getLeftWarrantyFee()+
                repayStagePlanBo.getLeftAmcFee()+
                repayStagePlanBo.getLeftInterest()+repayStagePlanBo.getLeftLateFee()+repayStagePlanBo.getLeftPrepaymentFee()+repayStagePlanBo.getLeftCompoundInterest());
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
     * 获取成分金额
     * @param componentAmount
     * @return
     */
    private Integer getComponentAmount(Integer componentAmount) {
        if(componentAmount != null) {
            return componentAmount;
        }
        return 0;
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
