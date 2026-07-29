package cn.caijiajia.feecalculator.service.v4;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/4/15 5:22 PM
 */
@AllArgsConstructor
@Getter
public enum RepayProcessBeanNameV4 {


    STMT_10000_PRE_CHECK("stmt10000PreCheck-还款预校验"),
    STMT_20000_BASE_INFO("stmt20000BaseInfo-基础信息封装"),
    STMT_30000_COUPON_CYCLE("stmt30000CouponCycle-还款优惠券循环"),
    STMT_40000_SCENE_CYCLE("stmt40000SceneCycle-还款场景循环"),
    STMT_50000_INFO_CALC("stmt50000InfoCalc-回灌、试算处理"),
    STMT_60001_PRE_STRATEGY("stmt60001PreStrategy-策略预准备"),
    STMT_60003_POST_STRATEGY("stmt60003PostStrategy-策略结果处理"),
    STMT_70000_MERGE_RESP("stmt70000MergeResp-还款明细处理"),
    STMT_70001_NEGOTIATE_INCOME("stmt70001NegotiateIncome-协商还款入账处理"),
    STMT_80000_BUILD_COUPON_RESP("stmt80000BuildCouponResp-优惠券响应封装"),
    STMT_90000_BUILD_REFUND_TRIAL("stmt90000RefundTrial-超挡板退款试算"),



    ORDER_10000_PRE_CHECK("order10000PreCheck-还款预校验"),
    ORDER_20000_BASE_INFO("order20000BaseInfo-基础信息封装"),
    ORDER_40000_SCENE_CYCLE("order40000SceneCycle-还款场景循环"),
    ORDER_50000_INFO_CALC("order50000InfoCalc-回灌、试算处理"),
    ORDER_60001_PRE_STRATEGY("order60001PreStrategy-策略预准备"),
    ORDER_60003_POST_STRATEGY("order60003PostStrategy-策略结果处理"),
    ORDER_70000_MERGE_RESP("order70000MergeResp-还款明细处理"),
    ORDER_70001_NEGOTIATE_INCOME("order70001NegotiateIncome-协商还款入账处理"),
    ORDER_90000_BUILD_REFUND_TRIAL("order90000RefundTrial-超挡板退款试算"),

    ;

    private final String desc;

}
