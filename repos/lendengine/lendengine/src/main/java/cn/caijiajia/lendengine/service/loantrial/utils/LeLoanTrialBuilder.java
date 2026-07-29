package cn.caijiajia.lendengine.service.loantrial.utils;

import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.feecalculator.common.v2.bo.AccountConfig;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v2.bo.SubTrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.service.loantrial.dto.req.BankStagePlanForTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.lendengine.util.ConvertUtils;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.sunline.feignclient.model.tnq.TNQBillDayRespFeign;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
public class LeLoanTrialBuilder {

    private LeLoanTrialBuilder() {
    }

    public static LeLoanTrialResp buildLoanTrialResp(LoanTrialResp resp) {
        return LeLoanTrialResp.builder()
                .productCd(resp.getProductCd())
                .annualFeeRate(resp.getAnnualFeeRate())
                .actualFeeRate(resp.getActualFeeRate())
                .actualAnnualFeeRate(resp.getActualAnnualFeeRate())
                .feeRealAnnualFeeRate(resp.getRealAnnualFeeRate())
                .bank(resp.getBank())
                .assetId(resp.getAssetId())
                .capitalIRR(resp.getCapitalIRR())
                .totalStage(resp.getTotalStage())
                .coupon(resp.getCoupon())
                .principal(resp.getPrincipal())
                .applyPrincipal(resp.getApplyPrincipal())
                .reducePrincipal(resp.getReducePrincipal())
                .totalInterest(resp.getTotalInterest())
                .totalWarrantyFee(resp.getTotalWarrantyFee())
                .totalAmcFee(resp.getTotalAmcFee())
                .totalAmount(resp.getTotalAmount())
                .discountAmount(resp.getDiscountAmount())
                .adjustAmount(resp.getAdjustAmount())
                .loanConfigs(resp.getLoanConfigs())
                .totalCutInterestRates(resp.getTotalCutInterestRates())
                .trialStagePlanForTrialRespList(buildTrialStagePlanForTrialRespList(resp.getTrialStagePlans(), resp.getSubTrialStagePlans()))
                .irrByDay(resp.getIrrByDay())
                .lendDays(resp.getLendDays())
                .build();

    }

    /**
     * 组装借款试算请求算费参数
     *
     * @param req le试算请求参数
     * @return 算费试算参数
     */
    public static LoanTrialReq assembleReqCommon(LeLoanTrialReq req) {
        LoanTrialReq trialReq = new LoanTrialReq();
        trialReq.setUid(req.getUid());
        trialReq.setReqSerial(req.getBizSerial());
        trialReq.setPrincipal(req.getPrincipal());
        trialReq.setBusinessType(req.getAccountType());
        trialReq.setLendDate(req.getLendDate());
        BigDecimal annualFeeRate = FeeRateAdaptorUtils.convertBigDecimal(req.getAnnualFeeRate());
        if (BooleanUtils.isTrue(req.isCalDiffFee()) && Objects.nonNull(req.getFeeDiffAnnualFeeRate())) {
            annualFeeRate = FeeRateAdaptorUtils.convertBigDecimal(req.getFeeDiffAnnualFeeRate());
        }
        trialReq.setAnnualFeeRate(annualFeeRate);
        trialReq.setBank(req.getBank());
        trialReq.setAssetId(req.getAssetId());
        trialReq.setTotalStage(req.getTotalStage());
        trialReq.setCoupon(buildCouponReq(req.getCoupon()));
        trialReq.setLendTrialScene(req.getLendTrialScene().name());
        trialReq.setBankStagePlans(buildBankStagePlanList(req.getBankStagePlanForTrialReqList()));
        trialReq.setExtInfo(ConvertUtils.toJsonObj(req.getExtInfo()));
        trialReq.setFlowScene(req.getFlowScene());
        return trialReq;
    }

    public static AccountConfig buildAccountConfig(TNQBillDayRespFeign tnqBillDayRespFeign) {
        return AccountConfig.builder()
                .outAccountDay(tnqBillDayRespFeign.getStmtDay())
                .repayDay(tnqBillDayRespFeign.getPmtDay())
                .build();
    }

    public static cn.caijiajia.lendengine.bo.Coupon buildCouponReq(cn.caijiajia.productconfig.common.bo.Coupon coupon) {
        if (coupon == null) {
            return null;
        }
        cn.caijiajia.lendengine.bo.Coupon req = new cn.caijiajia.lendengine.bo.Coupon();
        req.setCouponId(coupon.getCouponId());
        req.setUseConditions(coupon.getUseConditions());
        req.setCouponType(CouponType.valueOf(coupon.getCouponTypeEnum().name()));
        req.setValue(coupon.getValue());
        return req;
    }

    private static List<TrialStagePlanForTrialResp> buildTrialStagePlanForTrialRespList(List<TrialStagePlan> trialStagePlans, List<SubTrialStagePlan> subTrialStagePlans) {
        if (CollectionUtils.isEmpty(trialStagePlans)) {
            return Lists.newArrayList();
        }
        Map<Integer, SubTrialStagePlan> subTrialStagePlanMap = null;
        if (CollectionUtils.isNotEmpty(subTrialStagePlans)) {
            subTrialStagePlanMap = subTrialStagePlans.stream()
                    .collect(Collectors.toMap(SubTrialStagePlan::getStageNo, Function.identity()));
        }
        Map<Integer, SubTrialStagePlan> finalSubTrialStagePlanMap = subTrialStagePlanMap;
        List<TrialStagePlanForTrialResp> result = trialStagePlans.stream()
                .map(item -> {
                    TrialStagePlanForTrialResp.TrialStagePlanForTrialRespBuilder planBuilder = TrialStagePlanForTrialResp.builder()
                            .principal(item.getPrincipal())
                            .originalPrincipal(item.getOriginalPrincipal())
                            .couponPrincipal(item.getCouponPrincipal())
                            .schdTotRebatePrincipal(item.getSchdTotRebatePrincipal())
                            .adjustPrincipal(item.getAdjustPrincipal())
                            .interest(item.getInterest())
                            .originalInterest(item.getOriginalInterest())
                            .couponInterest(item.getCouponInterest())
                            .schdTotRebateInterest(item.getSchdTotRebateInterest())
                            .adjustInterest(item.getAdjustInterest())
                            .warrantyFee(item.getWarrantyFee())
                            .amcFee(item.getAmcFee())
                            .originalAmcFee(item.getOriginalAmcFee())
                            .adjustAmcFee(item.getAdjustAmcFee())
                            .couponAmcFee(item.getCouponAmcFee())
                            .schdTotRebateAmcFee(item.getSchdTotRebateAmcFee())
                            .originalWarrantyFee(item.getOriginalWarrantyFee())
                            .couponWarrantyFee(item.getCouponWarrantyFee())
                            .schdTotRebateWarrantyFee(item.getSchdTotRebateWarrantyFee())
                            .adjustWarrantyFee(item.getAdjustWarrantyFee())
                            .totalAmount(item.getTotalAmount())
                            .originalTotalAmount(item.getOriginalTotalAmount())
                            .stageNo(item.getStageNo())
                            .repaymentDate(item.getRepaymentDate())
                            .cutInterestRates(item.getCutInterestRates());


                    if (MapUtils.isNotEmpty(finalSubTrialStagePlanMap) && finalSubTrialStagePlanMap.containsKey(item.getStageNo())) {
                        SubTrialStagePlan subTrialStagePlan = finalSubTrialStagePlanMap.get(item.getStageNo());
                        planBuilder.origSchdGuarFeeIn(subTrialStagePlan.getOrigSchdGuarFeeIn())
                                .schdTotalGuarFeeIn(subTrialStagePlan.getSchdTotalGuarFeeIn())
                                .coupGuarFeeIn(subTrialStagePlan.getCoupGuarFeeIn())
                                .adjGuarFeeIn(subTrialStagePlan.getAdjGuarFeeIn())
                                .origSchdGuarFeeOut(subTrialStagePlan.getOrigSchdGuarFeeOut())
                                .schdTotalGuarFeeOut(subTrialStagePlan.getSchdTotalGuarFeeOut())
                                .coupGuarFeeOut(subTrialStagePlan.getCoupGuarFeeOut())
                                .adjGuarFeeOut(subTrialStagePlan.getAdjGuarFeeOut());
                    }
                    return planBuilder.build();
                })
                .collect(Collectors.toList());

        return result;
    }

    @SuppressWarnings("java:S1168")
    private static List<BankStagePlan> buildBankStagePlanList(List<BankStagePlanForTrialReq> bankStagePlanForTrialReqList) {
        if (CollectionUtils.isEmpty(bankStagePlanForTrialReqList)) {
            return null;
        }
        return bankStagePlanForTrialReqList.stream()
                .map(item -> BankStagePlan.builder()
                        .stageNo(item.getStageNo())
                        .interest(item.getInterest())
                        .principal(item.getPrincipal())
                        .repaymentDate(item.getRepaymentDate())
                        .warrantyFee(item.getWarrantyFee())
                        .build())
                .collect(Collectors.toList());
    }

    private static cn.caijiajia.productconfig.common.bo.Coupon buildCouponReq(cn.caijiajia.lendengine.bo.Coupon coupon) {
        if (coupon == null) {
            return null;
        }
        Coupon req = new Coupon();
        req.setCouponId(coupon.getCouponId());
        req.setUseConditions(coupon.getUseConditions());
        req.setCouponTypeEnum(CouponTypeEnum.valueOf(coupon.getCouponType().name()));
        req.setValue(coupon.getValue());
        return req;
    }

}
