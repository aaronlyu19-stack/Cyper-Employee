package cn.caijiajia.feecalculator.service;

import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.constant.ErrorCodeUtil;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.BankComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v3.resp.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-07-07.
 */
@Service
public class RepaySparklingReconTestService {

    @Autowired
    private Configs configs;

    public void validBillBizFlowResp(BillRepaymentTrialResp bizFlowResp,BillRepaymentTrialResp standResp) {
        if(standResp.getCouponRepaymentTrialResps().size() != bizFlowResp.getCouponRepaymentTrialResps().size()) {
            throw new CjjClientException(ErrorCode.BIZFLOW_COUPON_DEDUCT_RESP_ERR.getCode(),ErrorCode.BIZFLOW_COUPON_DEDUCT_RESP_ERR.getValue());
        }

        for (int i = 0; i < standResp.getCouponRepaymentTrialResps().size(); i ++) {
            try {
                valid(bizFlowResp.getCouponRepaymentTrialResps().get(i), standResp.getCouponRepaymentTrialResps().get(i),standResp.getCouponRepaymentTrialResps().size());
            } catch (Exception e) {
                System.out.println("对比异常，本次试算最终响应："+JSONObject.toJSONString(bizFlowResp));
                throw new RuntimeException(e);
            }
        }
    }

    private void valid(CouponRepaymentTrialResp bizflow, CouponRepaymentTrialResp stand, int coupSize) {

        try {
            validBizFlowResp(stand.getRepaymentTrialRespV3(), bizflow.getRepaymentTrialRespV3());
        } catch (Exception e) {
            CouponTypeEnum couponTypeEnum = bizflow.getCoupon() != null ? bizflow.getCoupon().getCouponType() : CouponTypeEnum.NONE;
            System.out.println("couponType:" + couponTypeEnum + ",期望：" + JSONObject.toJSONString(stand.getRepaymentTrialRespV3()) + ",实际：" + JSONObject.toJSONString(bizflow.getRepaymentTrialRespV3()));
            throw e;
        }
    }

    public void validBizFlowResp(RepaymentTrialRespV3 oldResp, RepaymentTrialRespV3 bizFlowResp) {

        if(oldResp.getOrderResultMap().size() != bizFlowResp.getOrderResultMap().size()
                || oldResp.getRepaymentDetailByDeducts().size() != bizFlowResp.getRepaymentDetailByDeducts().size()){
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_RESP_SIZE_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_RESP_SIZE_ERR.getValue());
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
            throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_SUM_REPAY_AMOUNR_ERR.getCode(), String.format("validOrderResult:扣款单总入账金额验证不一致!,oldDeductRepayAmount:%s,bizDeductRepayAmount:%s", oldDeductRepayAmount, bizDeductRepayAmount));
        }

        //订单结果总入账金额验证
        Integer oldOrderRepayAmount = oldResp.getOrderResultMap().values().stream().map(RepaymentOrderResult::getRepayAmount).reduce(0,Integer::sum);
        Integer bizOrderRepayAmount = bizFlowResp.getOrderResultMap().values().stream().map(RepaymentOrderResult::getRepayAmount).reduce(0,Integer::sum);
        if(amountError(oldOrderRepayAmount, bizOrderRepayAmount)) {
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_SUM_REPAY_AMOUNR_ERR.getCode(), String.format("validOrderResult:订单结果总入账金额验证不一致!,oldOrderRepayAmount:%s, bizOrderRepayAmount:%s", oldOrderRepayAmount, bizOrderRepayAmount));
        }

        //明细结果校验
        oldResp.getOrderResultMap().forEach((key, standOrderResult) -> {
            RepaymentOrderResult bizFlowOrderResult = bizFlowResp.getOrderResultMap().get(key);
            validOrderResult(standOrderResult, bizFlowOrderResult,oldResp);
        });

        for (int i = 0; i < oldResp.getRepaymentDetailByDeducts().size(); i ++) {
            validDeductDetail(bizFlowResp.getRepaymentDetailByDeducts().get(i), oldResp.getRepaymentDetailByDeducts().get(i),
                    oldResp.getRepaymentDetailByDeducts().size() == 1);
        }
    }

    public void validBizFlowResp(RepaymentTrialVirtuallyRespV3 oldResp, RepaymentTrialVirtuallyRespV3 bizFlowResp) {
        if(oldResp.getOrderResultMap().size() != bizFlowResp.getOrderResultMap().size()){
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_RESP_SIZE_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_RESP_SIZE_ERR.getValue());
        }

        //订单结果总入账金额验证
        Integer oldOrderRepayAmount = oldResp.getOrderResultMap().values().stream().map(RepaymentOrderResult::getRepayAmount).reduce(0,Integer::sum);
        Integer bizOrderRepayAmount = bizFlowResp.getOrderResultMap().values().stream().map(RepaymentOrderResult::getRepayAmount).reduce(0,Integer::sum);
        if(amountError(oldOrderRepayAmount, bizOrderRepayAmount)) {
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_SUM_REPAY_AMOUNR_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_SUM_REPAY_AMOUNR_ERR.getValue());
        }

        //明细结果校验
        oldResp.getOrderResultMap().forEach((key, standOrderResult) -> {
            RepaymentOrderResult bizFlowOrderResult = bizFlowResp.getOrderResultMap().get(key);
            validOrderResult(standOrderResult, bizFlowOrderResult, null);
        });
    }

    private void validOrderResult(RepaymentOrderResult standOrderResult, RepaymentOrderResult bizFlowOrderResult,RepaymentTrialRespV3 oldResp) {

        //订单汇总信息校验
        if(amountError(standOrderResult.getRepayAmount(),bizFlowOrderResult.getRepayAmount())
                || standOrderResult.getRepaymentPlanResults().size() != bizFlowOrderResult.getRepaymentPlanResults().size()) {

            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_RESP_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_RESP_ERR.getValue());
        }

        //订单汇总结清类型校验
        if(!standOrderResult.getEarlySettleType().equals(bizFlowOrderResult.getEarlySettleType())) {
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_SETTLE_TYPE_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_SETTLE_TYPE_ERR.getValue());
        }

        //订单汇总优惠券金额校验
        if(amountError(standOrderResult.getCouponReduceValue(),bizFlowOrderResult.getCouponReduceValue())) {
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_COUPON_AMT_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_COUPON_AMT_ERR.getValue());
        }

        //订单实还总金额校验
        /*if(amountError(standOrderResult.getRealTotPrincipal(), bizFlowOrderResult.getRealTotPrincipal())
                || amountError(standOrderResult.getRealTotFee(), bizFlowOrderResult.getRealTotFee())
                || amountError(standOrderResult.getRealTotWarrantyFee(), bizFlowOrderResult.getRealTotWarrantyFee())
                || amountError(standOrderResult.getRealTotEarlySettleFee(), bizFlowOrderResult.getRealTotEarlySettleFee())
                || amountError(standOrderResult.getRealTotInterest(), bizFlowOrderResult.getRealTotInterest())
                || amountError(standOrderResult.getRealTotLateFee(), bizFlowOrderResult.getRealTotLateFee())
                || amountError(0, bizFlowOrderResult.getRealTotMerchantFee())
                || amountError(0, bizFlowOrderResult.getRealTotCompoundInterest())
                || amountError(standOrderResult.getRebateValue(), bizFlowOrderResult.getRebateValue())) {
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_REAL_TOT_AMT_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_REAL_TOT_AMT_ERR.getValue());
        }*/

        for(int i = 0; i < standOrderResult.getRepaymentPlanResults().size(); i ++) {
            RepaymentPlanResult standPlanResult = standOrderResult.getRepaymentPlanResults().get(i);
            RepaymentPlanResult bizFlowPlanResult = bizFlowOrderResult.getRepaymentPlanResults().get(i);
            if(!standPlanResult.getStagePlanNo().equals(bizFlowPlanResult.getStagePlanNo())
                    || amountError(standPlanResult.getRepayAmount(),bizFlowPlanResult.getRepayAmount())
                    || !standPlanResult.getPlanStatus().equals(bizFlowPlanResult.getPlanStatus())
                    || amountError(standPlanResult.getAmount(),bizFlowPlanResult.getAmount())
                    || amountError(standPlanResult.getLeftAmount(),bizFlowPlanResult.getLeftAmount())
                    || standPlanResult.getAdjustAmountInfoBo().size() != bizFlowPlanResult.getAdjustAmountInfoBo().size()) {
                throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_PLAN_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_PLAN_ERR.getValue());
            }

            //校验具体的成分
            for(ComponentsEnum component : standPlanResult.getAdjustAmountInfoBo().keySet()){
                AdjustAmountInfoBo standComponent = standPlanResult.getAdjustAmountInfoBo().get(component);
                AdjustAmountInfoBo bizFlowComponent = bizFlowPlanResult.getAdjustAmountInfoBo().get(component);

                if(standComponent == null || bizFlowComponent == null){
                    throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_DEDACT_ERR.getCode(),ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_DEDACT_ERR.getValue());
                }

                if(amountError(standComponent.getChangeValue(),bizFlowComponent.getChangeValue())
                        || amountError(standComponent.getChangeLeftValue(),bizFlowComponent.getChangeLeftValue())
                        || amountError(standComponent.getChangeLeftValue(),bizFlowComponent.getChangeLeftValue())
                        || amountError(standComponent.getRepayCouponDownValue(),bizFlowComponent.getRepayCouponDownValue())
                        || amountError(standComponent.getReduceValue(),bizFlowComponent.getReduceValue())
                        || amountError(standComponent.getRepayValue(),bizFlowComponent.getRepayValue())
                        || amountError(standComponent.getPreRebateValue(),bizFlowComponent.getPreRebateValue())
                        || amountError(standComponent.getPostRebateValue(),bizFlowComponent.getPostRebateValue())) {

                    throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_ERR.getCode(),ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_ERR.getValue());
                }
            }
        }
    }

    private void validDeductDetail(RepaymentDetailByDeduct bizFlowDetail, RepaymentDetailByDeduct standDetail,boolean single) {
        if(amountError(standDetail.getCouponUseAmount(),bizFlowDetail.getCouponUseAmount())) {
            throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_DETAIL_COUPON_AMT_ERR.getCode(),ErrorCode.BIZFLOW_DEDUCT_DETAIL_COUPON_AMT_ERR.getValue());
        }

        //扣款单类型校验
        if((standDetail.getType() != null && !standDetail.getType().equals(bizFlowDetail.getType()))) {
            throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_DETAIL_TYPE_ERR.getCode(),ErrorCode.BIZFLOW_DEDUCT_DETAIL_TYPE_ERR.getValue());
        }

        //试算订单量校验
        if(standDetail.getRepaymentOrderInfos().size() != bizFlowDetail.getRepaymentOrderInfos().size()) {
            throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_DETAIL_ORDER_COUNT_ERR.getCode(),ErrorCode.BIZFLOW_DEDUCT_DETAIL_ORDER_COUNT_ERR.getValue());
        }

        Map<String, IncomeOrderTrialFeign> orderMap = bizFlowDetail.getRepaymentOrderInfos()
                .stream()
                .collect(Collectors.toMap(IncomeOrderTrialFeign::getBillNo, Function.identity()));

        for (int i = 0; i < standDetail.getRepaymentOrderInfos().size(); i ++) {
            IncomeOrderTrialFeign standOrder = standDetail.getRepaymentOrderInfos().get(i);
            validDeductOrder(orderMap.get(standOrder.getBillNo()), standOrder,single);
        }
    }

    private void validDeductOrder(IncomeOrderTrialFeign bizFlowOrder, IncomeOrderTrialFeign standOrder,boolean single) {
        if (!standOrder.getBillNo().equals(bizFlowOrder.getBillNo())
                || amountError(standOrder.getRepayAmount(),bizFlowOrder.getRepayAmount())
                || amountError(standOrder.getAmount(),bizFlowOrder.getAmount())
                || amountError(standOrder.getLeftAmount(),bizFlowOrder.getLeftAmount())) {

            throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getCode(), ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getValue());
        }

        if(amountError(standOrder.getEarlySettleAmount(),bizFlowOrder.getEarlySettleAmount())) {
            throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_ORDER_EARLY_SETTLE_ERR.getCode(), ErrorCode.BIZFLOW_DEDUCT_ORDER_EARLY_SETTLE_ERR.getValue());
        }

        for (int i = 0; i < standOrder.getIncomePlanTrialList().size(); i ++) {
            IncomePlanTrialFeign standPlan = standOrder.getIncomePlanTrialList().get(i);
            IncomePlanTrialFeign bizFlowPlan = bizFlowOrder.getIncomePlanTrialList().stream()
                    .filter(it->it.getTermId().equals(standPlan.getTermId())).findFirst().orElse(null);
            if(single && bizFlowPlan == null){
                throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getCode(), ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getValue());
            }

            if (!standPlan.getTermId().equals(bizFlowPlan.getTermId())
                    || amountError(standPlan.getRepayAmount(),bizFlowPlan.getRepayAmount())
                    || amountError(standPlan.getAmount(),bizFlowPlan.getAmount())
                    || amountError(standPlan.getLeftAmount(),bizFlowPlan.getLeftAmount())) {

                throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_PLAN_ERR.getCode(), ErrorCode.BIZFLOW_DEDUCT_PLAN_ERR.getValue());
            }

            for(String component : standPlan.getAdjustAmountInfoMap().keySet()){
                AdjustAmountInfoBoFeign standAmount = standPlan.getAdjustAmountInfoMap().get(component);
                AdjustAmountInfoBoFeign bizFlowAmount = bizFlowPlan.getAdjustAmountInfoMap().get(component);
                if(amountError(standAmount.getChangeValue(),bizFlowAmount.getChangeValue())
                        || amountError(standAmount.getChangeLeftValue(),bizFlowAmount.getChangeLeftValue())
                        || amountError(standAmount.getChangeLeftValue(),bizFlowAmount.getChangeLeftValue())
                        || amountError(standAmount.getRepayCouponDownValue(),bizFlowAmount.getRepayCouponDownValue())
                        || amountError(standAmount.getReduceValue(),bizFlowAmount.getReduceValue())
                        || amountError(standAmount.getRepayValue(),bizFlowAmount.getRepayValue())
                        || amountError(standAmount.getPreRebateValue(),bizFlowAmount.getPreRebateValue())
                        || amountError(standAmount.getPostRebateValue(),bizFlowAmount.getPostRebateValue())) {
                    throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_SUM_PLAN_COMP_ERR.getCode(),ErrorCode.BIZFLOW_DEDUCT_SUM_PLAN_COMP_ERR.getValue());
                }
            }
        }
    }

    private  boolean amountError(int left,int right){
        return Math.abs(left - right) > configs.getSparklingConfigs().getRepayGap();
    }






    /*******sparkling公式验证*****************************************************************************/

    public void validateSparklingPlan(List<StagePlanInfoBo> planInfoBos) {
        for (StagePlanInfoBo planInfoBo : planInfoBos) {
            validatePlan(planInfoBo);
        }
    }

    private void validatePlan(StagePlanInfoBo planInfoBo) {
        Map<ComponentsEnum, AdjustAmountInfoBo> map = planInfoBo.getAdjustAmountInfoBo();
        //校验必须有AMOUT
        ErrorCodeUtil.sparkingError(map.containsKey(ComponentsEnum.AMOUNT), ErrorCode.SPARKING_AMT_ERR);
        for (AdjustAmountInfoBo infoBo : planInfoBo.getAdjustAmountInfoBo().values()) {
            validateAmount(infoBo);
        }
    }

    private void validateAmount(AdjustAmountInfoBo amt) {
        ErrorCodeUtil.sparkingError(amt.getPreValue() >=0 , ErrorCode.SPARKING_COM_ERR);
        ErrorCodeUtil.sparkingError(amt.getPostValue() >=0 , ErrorCode.SPARKING_COM_ERR);
        ErrorCodeUtil.sparkingError(amt.getPreLeftValue() >=0 , ErrorCode.SPARKING_COM_ERR);
        ErrorCodeUtil.sparkingError(amt.getPostLeftValue() >=0 , ErrorCode.SPARKING_COM_ERR);
        ErrorCodeUtil.sparkingError(amt.getRepayValue() >=0 , ErrorCode.SPARKING_COM_ERR);
        //校验成分恒等
        ErrorCodeUtil.sparkingError(amt.getPostValue() - amt.getPreValue() == amt.getChangeValue(), ErrorCode.SPARKING_COM_ERR);
        ErrorCodeUtil.sparkingError(amt.getPostLeftValue() - amt.getPreLeftValue() == amt.getChangeLeftValue(), ErrorCode.SPARKING_COM_ERR);
        ErrorCodeUtil.sparkingError(amt.getPreValue() - amt.getPostValue() == amt.getReduceValue() + amt.getRepayCouponDownValue(), ErrorCode.SPARKING_COM_ERR);
        ErrorCodeUtil.sparkingError(amt.getRepayValue() + amt.getReduceValue() + amt.getRepayCouponDownValue()
                == amt.getPreLeftValue() - amt.getPostLeftValue(), ErrorCode.SPARKING_COM_ERR);
    }


    /**
     * 中原分润 回灌列表转换
     * @param args
     */
    public static void main(String[] args) {
        String abc = "{\"balanceItemList\":[{\"balanceItems\":[{\"amount\":17055,\"type\":\"PRINCIPAL\"},{\"amount\":0,\"type\":\"FEE\"},{\"amount\":0,\"type\":\"INTEREST\"},{\"amount\":0,\"type\":\"COMPOUND_INTEREST\"},{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"LATE_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"},{\"amount\":0,\"type\":\"EARLY_SETTLE_FEE\"},{\"amount\":17055,\"type\":\"AMOUNT\"}],\"currentItems\":[{\"amount\":17055,\"type\":\"PRINCIPAL\"},{\"amount\":0,\"type\":\"FEE\"},{\"amount\":0,\"type\":\"INTEREST\"},{\"amount\":0,\"type\":\"COMPOUND_INTEREST\"},{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"LATE_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"},{\"amount\":0,\"type\":\"EARLY_SETTLE_FEE\"},{\"amount\":17055,\"type\":\"AMOUNT\"}],\"stage\":3},{\"balanceItems\":[{\"amount\":16663,\"type\":\"PRINCIPAL\"},{\"amount\":0,\"type\":\"FEE\"},{\"amount\":0,\"type\":\"INTEREST\"},{\"amount\":0,\"type\":\"COMPOUND_INTEREST\"},{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"LATE_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"},{\"amount\":0,\"type\":\"EARLY_SETTLE_FEE\"},{\"amount\":16663,\"type\":\"AMOUNT\"}],\"currentItems\":[{\"amount\":16663,\"type\":\"PRINCIPAL\"},{\"amount\":0,\"type\":\"FEE\"},{\"amount\":0,\"type\":\"INTEREST\"},{\"amount\":0,\"type\":\"COMPOUND_INTEREST\"},{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"LATE_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"},{\"amount\":0,\"type\":\"EARLY_SETTLE_FEE\"},{\"amount\":16663,\"type\":\"AMOUNT\"}],\"stage\":2},{\"balanceItems\":[{\"amount\":16282,\"type\":\"PRINCIPAL\"},{\"amount\":39,\"type\":\"FEE\"},{\"amount\":0,\"type\":\"INTEREST\"},{\"amount\":0,\"type\":\"COMPOUND_INTEREST\"},{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"LATE_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"},{\"amount\":10,\"type\":\"EARLY_SETTLE_FEE\"},{\"amount\":16331,\"type\":\"AMOUNT\"}],\"currentItems\":[{\"amount\":16282,\"type\":\"PRINCIPAL\"},{\"amount\":39,\"type\":\"FEE\"},{\"amount\":0,\"type\":\"INTEREST\"},{\"amount\":0,\"type\":\"COMPOUND_INTEREST\"},{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"LATE_FEE\"},{\"amount\":0,\"type\":\"MERCHANT_FEE\"},{\"amount\":10,\"type\":\"EARLY_SETTLE_FEE\"},{\"amount\":16331,\"type\":\"AMOUNT\"}],\"stage\":1}],\"bank\":\"HAIERCFC\",\"orderNo\":\"CH202108241000524\",\"repayAmount\":50049}";
        CommonRepayTrialResp resp = JSONObject.parseObject(abc, CommonRepayTrialResp.class);

        //资方试算结果
        List<BankStagePlan> bankRepayTrialPlans = Lists.newArrayList();

        if(CollectionUtils.isNotEmpty(resp.getBalanceItemList())){
            resp.getBalanceItemList().forEach(balanceItemPlan -> {
                Map<ComponentsEnum, BankComponentAmount> componentAmountMap = Maps.newHashMap();
                balanceItemPlan.getBalanceItems().forEach(balance -> {
                    BankComponentAmount componentAmount = new BankComponentAmount();
                    //应还金额
                    Integer schdAmt = balanceItemPlan.getCurrentItems().stream()
                            .filter(f->f.getType().equals(balance.getType()))
                            .mapToInt(CommonRepayTrialResp.BalanceItem::getAmount).sum();
                    componentAmount.setAmount(schdAmt);
                    //实还金额
                    componentAmount.setRepayAmount(balance.getAmount());
                    componentAmountMap.put(ComponentsEnum.valueOf(balance.getType()), componentAmount);
                });

                BankStagePlan bankStagePlan = BankStagePlan.builder()
                        .stageNo(balanceItemPlan.getStage())
                        .componentAmountMap(componentAmountMap)
                        .build();
                bankRepayTrialPlans.add(bankStagePlan);
            });
        }
        JSON.toJSONString(bankRepayTrialPlans);
    }

}
