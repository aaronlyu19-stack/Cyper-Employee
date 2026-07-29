package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow;

import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.ComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author zhangxin
 * @date 2020-12-04 10:42
 */
@Service
public class RepaymentCouponService {


    /**
     * 还款优惠券处理
     *
     * @param repayPlanBoList
     * @param coupon
     */
    public void couponTrial(List<StagePlanInfoBo> repayPlanBoList, Map<String, OrderInfoBo> originalOrderMap, RepayCoupon coupon) {
        List<CouponTypeEnum> repayCouponType = Lists.newArrayList(CouponTypeEnum.REPAY_INTEREST, CouponTypeEnum.REPAY_INTEREST_DISCOUNT);
        if (coupon == null || !repayCouponType.contains(coupon.getCouponType()) || coupon.getLeftValue() == 0) {
            return;
        }

        if (CouponTypeEnum.REPAY_INTEREST == coupon.getCouponType()) {
            //利息直减券
            repayInterestTrial(repayPlanBoList, originalOrderMap, coupon);
        } else if (CouponTypeEnum.REPAY_INTEREST_DISCOUNT == coupon.getCouponType()) {
            //利息折扣券
            repayInterestDiscountTrial(repayPlanBoList, originalOrderMap, coupon);
        }
    }

    private void repayInterestDiscountTrial(List<StagePlanInfoBo> stagePlanInfoBoList, Map<String, OrderInfoBo> originalOrderMap, RepayCoupon coupon) {
        //利息折扣券,折扣利率，7折传的是70
        BigDecimal discountRate = new BigDecimal(coupon.getRate())
                .divide(new BigDecimal(100), 6, BigDecimal.ROUND_HALF_UP);
        //折扣券剩余最大可使用金额
        int couponLeftValue = coupon.getLeftValue();

        for (StagePlanInfoBo stagePlanBo : stagePlanInfoBoList) {
            if (couponLeftValue <= 0) {
                return;
            }

            OrderInfoBo orderBo = originalOrderMap.get(stagePlanBo.getOrderNo());
            List<ComponentsEnum> couponUseComponents = getCouponUseComponents(orderBo);


            int usedAmount = interestDistinctUseAmount(stagePlanBo, discountRate, couponLeftValue, couponUseComponents);
            couponLeftValue -= usedAmount;
        }

    }

    private int interestDistinctUseAmount(StagePlanInfoBo stagePlanBo, BigDecimal discountRate, int couponLeftValue, List<ComponentsEnum> couponUseComponents) {
        int usedAmount = 0;

        for (ComponentsEnum componentsEnum : couponUseComponents) {
            if (couponLeftValue == 0) {
                return usedAmount;
            }
            ComponentAmount planComponentAmount = stagePlanBo.getComponentAmountMap().get(componentsEnum);
            if (planComponentAmount == null || ObjectUtils.defaultIfNull(planComponentAmount.getLeftAmount(), 0) == 0) {
                continue;
            }

            BigDecimal leftAmount = new BigDecimal(planComponentAmount.getLeftAmount())
                    .multiply(discountRate)
                    .setScale(0, BigDecimal.ROUND_HALF_UP);

            //按折扣算减免的金额
            int distinctValue = planComponentAmount.getLeftAmount() - leftAmount.intValue();
            //本次实际可以减免的金额
            int componentCanUseAmount = Math.min(distinctValue, couponLeftValue);

            couponLeftValue -= componentCanUseAmount;
            usedAmount += componentCanUseAmount;

            //更新分期剩余应还金额
            updatePlanComponent(stagePlanBo, componentsEnum, planComponentAmount, componentCanUseAmount);
        }

        return usedAmount;
    }


    //利息直减券试算
    private void repayInterestTrial(List<StagePlanInfoBo> stagePlanInfoBoList, Map<String, OrderInfoBo> originalOrderMap, RepayCoupon coupon) {
        int couponValue = coupon.getLeftValue();

        for (StagePlanInfoBo stagePlanBo : stagePlanInfoBoList) {
            if (couponValue <= 0) {
                return;
            }

            OrderInfoBo orderBo = originalOrderMap.get(stagePlanBo.getOrderNo());
            List<ComponentsEnum> couponUseComponents = getCouponUseComponents(orderBo);

            int usedAmount = interestUseAmount(stagePlanBo, couponValue, couponUseComponents);
            couponValue -= usedAmount;
        }
    }

    private int interestUseAmount(StagePlanInfoBo stagePlanBo, int couponValue, List<ComponentsEnum> couponUseComponents) {
        int usedAmount = 0;
        for (ComponentsEnum componentsEnum : couponUseComponents) {
            if (couponValue == 0) {
                return usedAmount;
            }

            ComponentAmount planComponentAmount = stagePlanBo.getComponentAmountMap().get(componentsEnum);
            if (planComponentAmount == null || ObjectUtils.defaultIfNull(planComponentAmount.getLeftAmount(), 0) == 0) {
                continue;
            }

            int componentCanUseAmount = Math.min(couponValue, planComponentAmount.getLeftAmount());
            couponValue -= componentCanUseAmount;
            usedAmount += componentCanUseAmount;

            //更新分期剩余应还金额
            updatePlanComponent(stagePlanBo, componentsEnum, planComponentAmount, componentCanUseAmount);
        }

        return usedAmount;
    }

    private List<ComponentsEnum> getCouponUseComponents(OrderInfoBo orderBo) {
        if (orderBo.getRepayTrialOrderConfigs() == null || CollectionUtils.isEmpty(orderBo.getRepayTrialOrderConfigs().getAllowCouponComponents())) {
            //默认优惠券调保费和手续费
            return Lists.newArrayList(ComponentsEnum.WARRANTY_FEE, ComponentsEnum.FEE);
        } else {
            return orderBo.getRepayTrialOrderConfigs().getAllowCouponComponents();
        }
    }

    private void updatePlanComponent(StagePlanInfoBo stagePlanBo, ComponentsEnum componentsEnum, ComponentAmount planComponentAmount, int couponReduceValue) {
//        planComponentAmount.setAmount(planComponentAmount.getAmount() - couponReduceValue);
//        planComponentAmount.setLeftAmount(planComponentAmount.getLeftAmount() - couponReduceValue);

        AdjustAmountInfoBo adjustAmountInfoBo = OrderService.buildAdjustAmountInfo(stagePlanBo.getAdjustAmountInfoBo().get(componentsEnum),
                couponReduceValue, 0, 0);
        stagePlanBo.getAdjustAmountInfoBo().put(componentsEnum, adjustAmountInfoBo);
    }


}
