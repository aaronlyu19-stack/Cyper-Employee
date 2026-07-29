package cn.caijiajia.feecalculator.service;

import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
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
import org.junit.Ignore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-07-07.
 */
@Service
@Ignore
public class RepayTrialReconService {

    @Autowired
    private Configs configs;

    public void validBillBizFlowResp(BillRepaymentTrialResp bizFlowResp,BillRepaymentTrialResp standResp) {
        if(standResp.getCouponRepaymentTrialResps().size() != bizFlowResp.getCouponRepaymentTrialResps().size()) {
            throw new CjjClientException(ErrorCode.BIZFLOW_COUPON_DEDUCT_RESP_ERR.getCode(),ErrorCode.BIZFLOW_COUPON_DEDUCT_RESP_ERR.getValue());
        }

        for (int i = 0; i < standResp.getCouponRepaymentTrialResps().size(); i ++) {
            valid(bizFlowResp.getCouponRepaymentTrialResps().get(i), standResp.getCouponRepaymentTrialResps().get(i),standResp.getCouponRepaymentTrialResps().size());
        }
    }

    private void valid(CouponRepaymentTrialResp bizflow, CouponRepaymentTrialResp stand, int coupSize) {
        if(coupSize == 2){
            //账单制入账试算，如果传两个优惠券，默认排除couponType为NONE的结果，不做对账
            if(Objects.equals(stand.getCoupon().getCouponType(), CouponTypeEnum.NONE)) {
                return;
            }
        }
        validBizFlowResp(stand.getRepaymentTrialRespV3(), bizflow.getRepaymentTrialRespV3());
    }

    public void validBizFlowResp(RepaymentTrialRespV3 oldResp, RepaymentTrialRespV3 bizFlowResp) {
        if(oldResp.getOrderResultMap().size() != bizFlowResp.getOrderResultMap().size()){
            mulitEpOrderEarlySettleError(oldResp);
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_RESP_SIZE_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_RESP_SIZE_ERR.getValue());
        }

        if (oldResp.getRepaymentDetailByDeducts().size() != bizFlowResp.getRepaymentDetailByDeducts().size()) {
            throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_RESP_ERR.getCode(),ErrorCode.BIZFLOW_DEDUCT_RESP_ERR.getValue());
        }

        //明细结果校验
        oldResp.getOrderResultMap().forEach((key, standOrderResult) -> {
            RepaymentOrderResult bizFlowOrderResult = bizFlowResp.getOrderResultMap().get(key);
            if(bizFlowOrderResult == null) {
                mulitEpOrderEarlySettleError(oldResp);
            }
            validOrderResult(standOrderResult, bizFlowOrderResult,oldResp);
        });

        for (int i = 0; i < oldResp.getRepaymentDetailByDeducts().size(); i ++) {
            validDeductDetail(bizFlowResp.getRepaymentDetailByDeducts().get(i), oldResp.getRepaymentDetailByDeducts().get(i),
                    oldResp.getRepaymentDetailByDeducts().size() == 1);
        }

        //汇总结果校验
        oldResp.getOrderResultMap().forEach((key, standOrderResult) -> {
            RepaymentOrderResult bizFlowOrderResult = bizFlowResp.getOrderResultMap().get(key);
            validSumOrderResult(standOrderResult, bizFlowOrderResult);
        });

        for (int i = 0; i < oldResp.getRepaymentDetailByDeducts().size(); i ++) {
            validSumDeductDetail(bizFlowResp.getRepaymentDetailByDeducts().get(i), oldResp.getRepaymentDetailByDeducts().get(i),
                    oldResp.getRepaymentDetailByDeducts().size() == 1);
        }

    }

    private void validOrderResult(RepaymentOrderResult standOrderResult, RepaymentOrderResult bizFlowOrderResult,RepaymentTrialRespV3 oldResp) {

        //订单汇总结清类型校验
        if(!standOrderResult.getEarlySettleType().equals(bizFlowOrderResult.getEarlySettleType())) {
            mulitEpOrderEarlySettleError(oldResp);
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_SETTLE_TYPE_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_SETTLE_TYPE_ERR.getValue());
        }

        //订单汇总优惠券金额校验
        if(amountError(standOrderResult.getCouponReduceValue(),bizFlowOrderResult.getCouponReduceValue())) {
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_COUPON_AMT_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_COUPON_AMT_ERR.getValue());
        }

        for(int i = 0; i < standOrderResult.getRepaymentPlanResults().size(); i ++) {
            RepaymentPlanResult standPlanResult = standOrderResult.getRepaymentPlanResults().get(i);
            RepaymentPlanResult bizFlowPlanResult = bizFlowOrderResult.getRepaymentPlanResults().get(i);

            //排除sparkling获取已入账之后的订单信息
            AdjustAmountInfoBo standPrinAmount = standPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.PRINCIPAL);
            AdjustAmountInfoBo bizFlowPrinAmount = bizFlowPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.PRINCIPAL);
            if(standPrinAmount !=null && bizFlowPrinAmount !=null
                    && (amountError(standPrinAmount.getPreLeftValue() ,bizFlowPrinAmount.getPreLeftValue())
                    || amountError(standPrinAmount.getPostLeftValue() ,bizFlowPrinAmount.getPostLeftValue())
                    || amountError(standPrinAmount.getChangeValue() ,bizFlowPrinAmount.getChangeValue())
                    || amountError(standPrinAmount.getChangeLeftValue() ,bizFlowPrinAmount.getChangeLeftValue())
                    || amountError(standPrinAmount.getRepayCouponDownValue() ,bizFlowPrinAmount.getRepayCouponDownValue())
                    || amountError(standPrinAmount.getReduceValue(),bizFlowPrinAmount.getReduceValue())
                    || amountError(standPrinAmount.getRepayValue() ,bizFlowPrinAmount.getRepayValue()))) {

                int difValue = Math.abs(bizFlowPrinAmount.getPreLeftValue() - standPrinAmount.getPreLeftValue());
                if(difValue == standPrinAmount.getRepayValue()){
                    throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_PLAN_PRINCAL_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_PLAN_PRINCAL_ERR.getValue());
                }
                mulitEpOrderEarlySettleError(oldResp);
                throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_PLAN_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_PLAN_ERR.getValue());
            }

            AdjustAmountInfoBo standSettleAmount = standPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.EARLY_SETTLE_FEE);
            AdjustAmountInfoBo bizFlowSettleAmount = bizFlowPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.EARLY_SETTLE_FEE);
            if(standSettleAmount !=null && bizFlowSettleAmount !=null
                    && (amountError(standSettleAmount.getChangeValue() ,bizFlowSettleAmount.getChangeValue())
                    || amountError(standSettleAmount.getChangeLeftValue() ,bizFlowSettleAmount.getChangeLeftValue())
                    || amountError(standSettleAmount.getRepayCouponDownValue() ,bizFlowSettleAmount.getRepayCouponDownValue())
                    || amountError(standSettleAmount.getReduceValue(),bizFlowSettleAmount.getReduceValue())
                    || amountError(standSettleAmount.getRepayValue() ,bizFlowSettleAmount.getRepayValue()))) {

                coupEarlySettleError(standOrderResult);
                mulitEpOrderEarlySettleError(oldResp);
                throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_PLAN_SETTLE_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_PLAN_SETTLE_ERR.getValue());
            }

            //校验具体的成分
            for(ComponentsEnum component : standPlanResult.getAdjustAmountInfoBo().keySet()){
                if (!component.equals(ComponentsEnum.AMOUNT)) {
                    AdjustAmountInfoBo standComponent = standPlanResult.getAdjustAmountInfoBo().get(component);
                    AdjustAmountInfoBo bizFlowComponent = bizFlowPlanResult.getAdjustAmountInfoBo().get(component);

                    if(standComponent == null || bizFlowComponent == null){
                        coupEarlySettleError(standOrderResult);
                        mulitEpOrderEarlySettleError(oldResp);
                        throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_DEDACT_ERR.getCode(),ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_DEDACT_ERR.getValue());
                    }

                    if(amountError(standComponent.getChangeValue(),bizFlowComponent.getChangeValue())
                            || amountError(standComponent.getChangeLeftValue(),bizFlowComponent.getChangeLeftValue())
                            || amountError(standComponent.getChangeLeftValue(),bizFlowComponent.getChangeLeftValue())
                            || amountError(standComponent.getRepayCouponDownValue(),bizFlowComponent.getRepayCouponDownValue())
                            || amountError(standComponent.getReduceValue(),bizFlowComponent.getReduceValue())
                            || amountError(standComponent.getRepayValue(),bizFlowComponent.getRepayValue())) {

                        coupEarlySettleError(standOrderResult);
                        mulitEpOrderEarlySettleError(oldResp);
                        throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_ERR.getCode(),ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_ERR.getValue());
                    }
                }
            }

            if(!standPlanResult.getStagePlanNo().equals(bizFlowPlanResult.getStagePlanNo())
                    || amountError(standPlanResult.getRepayAmount(),bizFlowPlanResult.getRepayAmount())
                    || !standPlanResult.getPlanStatus().equals(bizFlowPlanResult.getPlanStatus())
                    || standPlanResult.getAdjustAmountInfoBo().size() != bizFlowPlanResult.getAdjustAmountInfoBo().size()) {

                coupEarlySettleError(standOrderResult);
                mulitEpOrderEarlySettleError(oldResp);
                throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_PLAN_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_PLAN_ERR.getValue());
            }
        }

        //订单汇总信息校验
        if(amountError(standOrderResult.getRepayAmount(),bizFlowOrderResult.getRepayAmount())
                || standOrderResult.getRepaymentPlanResults().size() != bizFlowOrderResult.getRepaymentPlanResults().size()) {

            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_RESP_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_RESP_ERR.getValue());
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

                throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_SUM_REPAY_AMOUNT_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_SUM_REPAY_AMOUNT_ERR.getValue());
            }

            AdjustAmountInfoBo standAmount = standPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT);
            AdjustAmountInfoBo bizFlowAmount = bizFlowPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT);

            if(amountError(standAmount.getChangeValue() ,bizFlowAmount.getChangeValue())
                    || amountError(standAmount.getChangeLeftValue() ,bizFlowAmount.getChangeLeftValue())
                    || amountError(standAmount.getRepayCouponDownValue() ,bizFlowAmount.getRepayCouponDownValue())
                    || amountError(standAmount.getReduceValue(),bizFlowAmount.getReduceValue())
                    || amountError(standAmount.getRepayValue() ,bizFlowAmount.getRepayValue())) {

                throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_SUM_PLAN_COMP_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_SUM_PLAN_COMP_ERR.getValue());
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
        Map<String, IncomeOrderTrialFeign> orderMap = bizFlowDetail.getRepaymentOrderInfos()
                .stream()
                .collect(Collectors.toMap(IncomeOrderTrialFeign::getBillNo, Function.identity()));

        for (int i = 0; i < standDetail.getRepaymentOrderInfos().size(); i ++) {
            IncomeOrderTrialFeign standOrder = standDetail.getRepaymentOrderInfos().get(i);
            validSumDeductOrder(orderMap.get(standOrder.getBillNo()), standOrder,single);
        }
    }

    private void validDeductOrder(IncomeOrderTrialFeign bizFlowOrder, IncomeOrderTrialFeign standOrder,boolean single) {
        if (!standOrder.getBillNo().equals(bizFlowOrder.getBillNo())
                || amountError(standOrder.getRepayAmount(),bizFlowOrder.getRepayAmount())) {

            throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getCode(), ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getValue());
        }
        if(single) {
            if(amountError(standOrder.getEarlySettleAmount(),bizFlowOrder.getEarlySettleAmount())) {
                throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_ORDER_EARLY_SETTLE_ERR.getCode(), ErrorCode.BIZFLOW_DEDUCT_ORDER_EARLY_SETTLE_ERR.getValue());
            }
        }

        for (int i = 0; i < standOrder.getIncomePlanTrialList().size(); i ++) {
            IncomePlanTrialFeign standPlan = standOrder.getIncomePlanTrialList().get(i);
            IncomePlanTrialFeign bizFlowPlan = bizFlowOrder.getIncomePlanTrialList().stream()
                    .filter(it->it.getTermId().equals(standPlan.getTermId())).findFirst().orElse(null);
            if(single && bizFlowPlan == null){
                throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getCode(), ErrorCode.BIZFLOW_DEDUCT_ORDER_ERR.getValue());
            }
            if(bizFlowPlan == null){
                continue;
            }

            if (!standPlan.getTermId().equals(bizFlowPlan.getTermId())
                    || amountError(standPlan.getRepayAmount(),bizFlowPlan.getRepayAmount())) {

                throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_PLAN_ERR.getCode(), ErrorCode.BIZFLOW_DEDUCT_PLAN_ERR.getValue());
            }

            if(single) {
                //校验具体的成分
                for(String component : standPlan.getAdjustAmountInfoMap().keySet()){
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
        if(single) {
            if (!standOrder.getBillNo().equals(bizFlowOrder.getBillNo())
                    || amountError(standOrder.getAmount(),bizFlowOrder.getAmount())
                    || amountError(standOrder.getLeftAmount(),bizFlowOrder.getLeftAmount())) {

                throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_SUM_ORDER_ERR.getCode(), ErrorCode.BIZFLOW_DEDUCT_SUM_ORDER_ERR.getValue());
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

                throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_SUM_PLAN_ERR.getCode(), ErrorCode.BIZFLOW_DEDUCT_SUM_PLAN_ERR.getValue());
            }

            AdjustAmountInfoBoFeign standAmount = standPlan.getAdjustAmountInfoMap().get(ComponentsEnum.AMOUNT.name());
            AdjustAmountInfoBoFeign bizFlowAmount = bizFlowPlan.getAdjustAmountInfoMap().get(ComponentsEnum.AMOUNT.name());
            if(amountError(standAmount.getChangeValue(),bizFlowAmount.getChangeValue())
                    || amountError(standAmount.getChangeLeftValue(),bizFlowAmount.getChangeLeftValue())
                    || amountError(standAmount.getChangeLeftValue(),bizFlowAmount.getChangeLeftValue())
                    || amountError(standAmount.getRepayCouponDownValue(),bizFlowAmount.getRepayCouponDownValue())
                    || amountError(standAmount.getReduceValue(),bizFlowAmount.getReduceValue())
                    || amountError(standAmount.getRepayValue(),bizFlowAmount.getRepayValue())) {
                throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_SUM_PLAN_COMP_ERR.getCode(),ErrorCode.BIZFLOW_DEDUCT_SUM_PLAN_COMP_ERR.getValue());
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
                throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_PLAN_SETTLE_ERR.getCode(),ErrorCode.BIZFLOW_DEDUCT_PLAN_SETTLE_ERR.getValue());
            }
            throw new CjjClientException(ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_ERR.getCode(),ErrorCode.BIZFLOW_DEDUCT_PLAN_COMP_ERR.getValue());
        }
    }

    private  boolean amountError(int left,int right){
        return Math.abs(left - right) > configs.getSparklingConfigs().getRepayGap();
    }

    /**
     * 优惠券提前结清场景
     * @param standOrderResult
     * @return
     */
    private void coupEarlySettleError(RepaymentOrderResult standOrderResult) {
        if(standOrderResult.getCouponReduceValue() > 0
                && Objects.equals(EarlySettleTypeEnum.ALL_EARLY_SETTLE,standOrderResult.getEarlySettleType())){
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_COUP_SETTLE_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_COUP_SETTLE_ERR.getValue());
        }
    }

    /**
     * 多还享花提前结清场景
     * @param oldResp
     */
    private void mulitEpOrderEarlySettleError(RepaymentTrialRespV3 oldResp){
        long epSize = oldResp.getOrderResultMap().keySet().stream().filter(f->f.startsWith("EP") || f.startsWith("FP")).count();
        if(epSize > 1){
            throw new CjjClientException(ErrorCode.BIZFLOW_ORDER_RESP_EP_SIZE_ERR.getCode(),ErrorCode.BIZFLOW_ORDER_RESP_EP_SIZE_ERR.getValue());
        }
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
