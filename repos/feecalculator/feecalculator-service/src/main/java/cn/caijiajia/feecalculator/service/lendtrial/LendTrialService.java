package cn.caijiajia.feecalculator.service.lendtrial;

import cn.caijiajia.feecalculator.common.bo.MonthEndConfig;
import cn.caijiajia.feecalculator.common.bo.StagePlanBo;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.LendTrialReq;
import cn.caijiajia.feecalculator.common.req.LendingTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendTrialResp;
import cn.caijiajia.feecalculator.common.resp.LendingTrialResp;
import cn.caijiajia.feecalculator.common.resp.calc.CalcPlanIrrResp;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.feecalculator.common.util.coupon.RateUtils;
import cn.caijiajia.feecalculator.service.interest.CalculationMethod;
import cn.caijiajia.feecalculator.service.interest.impl.EqualPrincipalAndFeeService;
import cn.caijiajia.fundconfig.common.constant.lendrule.RepayDayTypeEnum;
import cn.caijiajia.loanutil.util.more.preconditions.CjjClientPreconditions;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CalculationMethodEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.productconfig.common.constant.RateType;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Name: LendTrialService<br>
 * Date: 2018/8/29<br>
 * Time: 上午10:55<br>
 *
 * @author yaocheng
 */
@Service
@Slf4j
public class LendTrialService {

    @Autowired
    private CalculationMethodFactory calculationMethodFactory;

    @Autowired
    private CouponService couponService;

    @Autowired
    private EqualPrincipalAndFeeService equalPrincipalAndFeeService;

    /**
     * 试算入口
     */
    public LendingTrialResp getLendTrialResps(LendingTrialReq lendingTrialReq) {

        // 拆分放款不允许使用优惠券
        validateCoupon(lendingTrialReq);

        List<LendTrialResp> lendTrialResps = Lists.newArrayList();
        List<LendingTrialReq.LendingTrial> lendingTrials = lendingTrialReq.getLendingTrials();

        for(LendingTrialReq.LendingTrial lendingTrial : lendingTrials){
            //原始放款日期
            Date originalLendDate = lendingTrial.getLendDate() == null ? new Date() : lendingTrial.getLendDate();

            if(needDealMonthEndLendDate(lendingTrial, originalLendDate)) {
                //调整第一期放款日期为固定的日期
                dealMonthEndLendDate(lendingTrial, originalLendDate);
            }

            CalculationMethod calculationMethod = calculationMethodFactory.getCalculationMethod(lendingTrial.getType());
            LendTrialReq lendTrialReq = getLendTrialReq(lendingTrial);
            List<LendTrialResp> originalLendTrialResp = calculationMethod.getLendTrialList(lendTrialReq);

            // 统一处理优惠券信息
            if (lendingTrialReq.getCoupon() != null) {
                lendTrialReq.setCoupon(lendingTrialReq.getCoupon());
                originalLendTrialResp = couponService.computeWishCoupon(originalLendTrialResp, lendTrialReq, lendingTrial, originalLendDate);
            }else {
                if(needDealMonthEndLendDate(lendingTrial, originalLendDate)) {
                    //重新计算第一期保费
                    couponService.dealFirstPlanWarranty(originalLendDate, lendTrialReq, originalLendTrialResp);
                }
            }



            // 组合分期，统一使用优惠券
            lendTrialResps.addAll(originalLendTrialResp);
        }
        lendTrialResps = mergeTrialPlans(lendTrialResps);
        return buildLendTrialResp(lendTrialResps);
    }



    public static boolean needDealMonthEndLendDate(LendingTrialReq.LendingTrial lendingTrial, Date originalLendDate){
        if(lendingTrial.getMonthEndConfig() != null){
            if(RepayDayTypeEnum.DAY2DAY_ME.toString().equals(lendingTrial.getMonthEndConfig().getType())){

                if(CalculationMethodEnum.SYNC_WITH_BANK == lendingTrial.getType()
                        || CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE == lendingTrial.getType()){
                    throw new CjjClientException(ErrorCode.ERR_LEND_CONFIG.getCode(), ErrorCode.ERR_LEND_CONFIG.getValue());
                }

                MonthEndConfig monthEndConfig = lendingTrial.getMonthEndConfig();
                //放款日期
                int lendDay = new DateTime(originalLendDate).getDayOfMonth();
                if(monthEndConfig.getLoanDay().contains(lendDay)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void dealMonthEndLendDate(LendingTrialReq.LendingTrial lendingTrial, Date originalLendDate) {
        MonthEndConfig monthEndConfig = lendingTrial.getMonthEndConfig();
        //月末放款日期处理
        int lendDay = new DateTime(originalLendDate).getDayOfMonth();

        if(monthEndConfig.getLoanDay().contains(lendDay)) {
            Date lendDate = new DateTime(originalLendDate).minusDays(lendDay - monthEndConfig.getRepayDay()).plusDays(1).toDate();
            lendingTrial.setLendDate(lendDate);
        }
    }


    private LendTrialReq getLendTrialReq(LendingTrialReq.LendingTrial lendingTrial) {
        LendTrialReq lendTrialReq = new LendTrialReq();
        if(equalPrincipalFeeList.contains(lendingTrial.getType())){
            BeanUtils.copyProperties(lendingTrial.getEqualPrincipalAndEqualFee(), lendTrialReq);
        }else if(CalculationMethodEnum.SYNC_WITH_BANK.equals(lendingTrial.getType())){
            lendTrialReq.setBusinessType(lendingTrial.getSyncWithBank().getBusinessType().toString());
            BeanUtils.copyProperties(lendingTrial.getSyncWithBank(), lendTrialReq);
        }else if(CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE_BY_DAY.equals(lendingTrial.getType())){
            BeanUtils.copyProperties(lendingTrial.getEqualPrincipalAndFeeByDay(), lendTrialReq);
        }else if(CalculationMethodEnum.SYNC_WITH_BANK_AND_WARRANTY_FEE.equals(lendingTrial.getType())){
            BeanUtils.copyProperties(lendingTrial.getSyncWithBankAndWarrantyFee(), lendTrialReq);
        }else{
            throw new CjjClientException(ErrorCode.ERR_NO_CALC_TYPE_CODE.getCode(),
                    ErrorCode.ERR_NO_CALC_TYPE_CODE.getValue() + " calculationMethod = " + lendingTrial.getType());
        }
        lendTrialReq.setTypes(lendingTrial.getType().toString());
        lendTrialReq.setLendDate(lendingTrial.getLendDate());
        if (lendTrialReq.getAnnualFeeRate() == null) {
            lendTrialReq.setAnnualFeeRate(RateUtils.getYearRate(lendTrialReq.getRate()));
        }
        lendTrialReq.setOriginalFeeRate(lendTrialReq.getAnnualFeeRate());
        return lendTrialReq;
    }


    private void validateCoupon(LendingTrialReq lendingTrialReq) {
        // 拆分放款，不支持优惠券
        if (splitLend(lendingTrialReq)) {
            CjjClientPreconditions.isNull(lendingTrialReq.getCoupon(), "拆分放款不支持优惠券！");
        }
    }

    // 判断是否拆分放款：传进来的资方List判断
    private boolean splitLend(LendingTrialReq lendingTrialReq) {
        List<LendingTrialReq.LendingTrial> lendingTrials = lendingTrialReq.getLendingTrials();
        if (CollectionUtils.isNotEmpty(lendingTrials)) {
            return lendingTrials.size() > 1;
        }
        return false;
    }

    /**
     * 新逻辑必须通过 coupon 传入 而不是 coupon id
     */
    private static boolean isFixedFeeRateCoupon(LendTrialReq lendTrialReq) {
        final Coupon coupon = lendTrialReq.getCoupon();
        if (coupon != null && coupon.getCouponTypeEnum() == CouponTypeEnum.FIXED_FEE_RATE_COUPON) {
            final Map<RateType, BigDecimal> fixedFeeRate = coupon.getFixedFeeRate();
            if (fixedFeeRate == null) {
                throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "固定费率必须传入");
            }
            if (fixedFeeRate.size() != 1) {
                throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "固定费率 size 需要为1");
            }
            final BigDecimal feeRate = Iterables.getOnlyElement(fixedFeeRate.values());
            if (feeRate==null||feeRate.compareTo(BigDecimal.ZERO)<0) {
                throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "固定费率需要大于0");
            }
            return true;
        }
        return false;
    }


    private List<CalculationMethodEnum> equalPrincipalFeeList = Lists.newArrayList(
            CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE,
            CalculationMethodEnum.EQUAL_PRINCIPAL_AND_EQUAL_FEE,
            CalculationMethodEnum.EQUAL_PRINCIPAL_AND_FEE_AND_WARRANTY_FEE
    );

    private LendingTrialResp buildLendTrialResp(List<LendTrialResp> lendTrialResps){
        List<LendingTrialResp.LendPlanTrial> lendPlanTrials = Lists.newArrayList();
        String feeRateDsp = "";
        BigDecimal calculationIRR = new BigDecimal(0);
        for(LendTrialResp lendTrialResp : lendTrialResps){
            feeRateDsp = lendTrialResp.getFeeRateDsp();
            lendPlanTrials.add(buildTrialPlans(lendTrialResp));
            calculationIRR = lendTrialResp.getCalculationIRR();
        }
        return buildLendingTrialResp(lendPlanTrials, feeRateDsp, calculationIRR);
    }

    private LendingTrialResp buildLendingTrialResp(List<LendingTrialResp.LendPlanTrial> lendPlanTrials, String feeRateDsp, BigDecimal calculationIRR){
        Integer repaymentTotal = 0;
        Integer fee = 0;
        Integer principal = 0;
        for (LendingTrialResp.LendPlanTrial lendPlanTrial : lendPlanTrials) {
            repaymentTotal += lendPlanTrial.getTotalAmount();
            fee += lendPlanTrial.getFee();
            principal += lendPlanTrial.getPrincipal();
        }
        BigDecimal monthFeeRate = null;
        if(calculationIRR != null ){
            monthFeeRate = FunctionTools.calcMonthFeeRate(calculationIRR, lendPlanTrials.size(), principal).multiply(new BigDecimal(100));
            calculationIRR = calculationIRR.multiply(new BigDecimal(100));
        }
        return LendingTrialResp.builder()
                .discountAmount(computeDiscountAmount(lendPlanTrials))
                .totalAmount(repaymentTotal)
                .fee(fee)
                .calculationIRR(calculationIRR)
                .monthFeeRate(monthFeeRate)
                .feeRateDsp(feeRateDsp)
                .trialPlans(lendPlanTrials)
                .principal(principal)
                .build();
    }


    private LendingTrialResp.LendPlanTrial buildTrialPlans(LendTrialResp lendTrialResp){
        return LendingTrialResp.LendPlanTrial.builder()
                .fee(nullToZero(lendTrialResp.getFee()))
                .originalFee(nullToZero(lendTrialResp.getOriginalFee()))
                .principal(nullToZero(lendTrialResp.getPrincipal()))
                .originalPrincipal(nullToZero(lendTrialResp.getOriginalPrincipal()))
                .stageNo(nullToZero(lendTrialResp.getStage()))
                .warrantyFee(nullToZero(lendTrialResp.getWarrantyFee()))
                .originalWarrantyFee(nullToZero(lendTrialResp.getOriginalWarrantyFee()))
                .totalAmount(nullToZero(lendTrialResp.getTotalAmt()))
                .repaymentDate(lendTrialResp.getRepayDay())
                .build();
    }

    private static Integer nullToZero(Integer i) {
        return ObjectUtils.defaultIfNull(i, 0);
    }

    private static Integer computeDiscountAmount(List<LendingTrialResp.LendPlanTrial> lendingTrials) {
        // discount amount 可以为负数 14->24
        int result = 0;
        for (LendingTrialResp.LendPlanTrial lendingTrial : lendingTrials) {
            final Integer originalFee = lendingTrial.getOriginalFee();
            final Integer originalWarrantyFee = lendingTrial.getOriginalWarrantyFee();
            result += nullToZero(originalFee) - nullToZero(lendingTrial.getFee());
            result += nullToZero(originalWarrantyFee) - nullToZero(lendingTrial.getWarrantyFee());
        }
        return result;
    }

    private List<LendTrialResp> mergeTrialPlans(List<LendTrialResp> lendTrialResps) {
        Map<String, LendTrialResp> map = Maps.newHashMap();
        for (LendTrialResp lendTrialResp : lendTrialResps) {
            if (map.containsKey(String.valueOf(lendTrialResp.getStage()))) {
                LendTrialResp lt = map.get(String.valueOf(lendTrialResp.getStage()));
                lt.setFee(lt.getFee() + lendTrialResp.getFee());
                lt.setOriginalFee(lt.getOriginalFee() + lendTrialResp.getOriginalFee());
                lt.setPrincipal(lt.getPrincipal() + lendTrialResp.getPrincipal());
                lt.setOriginalPrincipal(nullToZero(lt.getOriginalPrincipal()) + nullToZero(lendTrialResp.getOriginalPrincipal()));
                lt.setWarrantyFee(lt.getWarrantyFee() + lendTrialResp.getWarrantyFee());
                lt.setOriginalWarrantyFee(nullToZero(lt.getOriginalWarrantyFee()) + nullToZero(lendTrialResp.getOriginalWarrantyFee()));
                lt.setTotalAmt(lt.getTotalAmt() + lendTrialResp.getTotalAmt());
                lt.setFeeRateDsp(lendTrialResp.getFeeRateDsp());
                map.put(String.valueOf(lendTrialResp.getStage()), lt);
            } else {
                map.put(String.valueOf(lendTrialResp.getStage()), lendTrialResp);
            }

        }
        List<LendTrialResp> lendPlanTrials = Lists.newArrayList(map.values());
        lendPlanTrials.sort(Comparator.comparing(LendTrialResp :: getStage));
        return lendPlanTrials;
    }

    /**
     * 根据分期计划计算名义、实际年化费率
     * @param stagePlanBos
     * @return
     */
    public CalcPlanIrrResp calcPlanIRR(List<StagePlanBo> stagePlanBos){
        int totalPrincipal = stagePlanBos.stream().mapToInt(StagePlanBo::getPrincipal).sum();

        if(totalPrincipal == 0){
            return CalcPlanIrrResp.builder()
                    .nameAnnualFeeRate(new BigDecimal(0))
                    .realAnnualFeeRate(new BigDecimal(0))
                    .build();
        }

        List<Integer> stagePlanAmountList = stagePlanBos.stream()
                .map(stagePlanBo -> stagePlanBo.getPrincipal() + stagePlanBo.getFee() + ObjectUtils.defaultIfNull(stagePlanBo.getWarrantyFee(), 0) + ObjectUtils.defaultIfNull(stagePlanBo.getAmcFee(), 0))
                .collect(Collectors.toList());

        int totalAmount = stagePlanAmountList.stream().reduce(Integer::sum).orElse(0);

        BigDecimal realAnnualFeeRate = FunctionTools.calcIRR(totalPrincipal, stagePlanAmountList).setScale(4, RoundingMode.HALF_UP);

        BigDecimal nameAnnualFeeRate = FunctionTools.calcNominalIRR(totalPrincipal, totalAmount, stagePlanBos.size()).setScale(4, RoundingMode.HALF_UP);

        return CalcPlanIrrResp.builder()
                .nameAnnualFeeRate(nameAnnualFeeRate)
                .realAnnualFeeRate(realAnnualFeeRate)
                .build();
    }
}
