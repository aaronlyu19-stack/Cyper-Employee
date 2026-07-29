package cn.caijiajia.lendengine.common.constant;

import cn.caijiajia.coupon.common.constants.CouponStatus;
import org.apache.commons.compress.utils.Sets;

import java.util.Set;

/**
 * 优惠券相关常量
 *
 * @author 黄昊
 * @date 2024/6/18 3:32 PM
 */
public class CouponConstants {

    public static String COUPON_DISABLED_MSG = "本次放款合作方不支持使用该优惠券";
    public static String COUPON_DISABLED_CODE = "1001";

    public static String REPAYMENT_WAY_TYPE = "ANY_REPAY";

    public static String BALANCE_TRANSFER_ANY_REPAY = "BALANCE_TRANSFER_ANY_REPAY";
    public static String CASH_ANY_REPAY = "CASH_ANY_REPAY";

    public static String COUPON_DISABLED_LEND_AMOUNT_MSG = "本次放款金额不支持使用该优惠券";
    public static String COUPON_DISABLED_LEND_AMOUNT_CODE = "1002";

    public static String COUPON_DISABLED_LEND_STAGE_MSG = "本次放款分期不支持使用该优惠券";
    public static String COUPON_DISABLED_LEND_STAGE_CODE = "1003";

    public static String COUPON_DISABLED_FIRST_LOAN_MSG = "本次放款非首次借款不支持使用该优惠券";
    public static String COUPON_DISABLED_FIRST_LOAN_CODE = "1004";

    public static String COUPON_DISABLED_MAX_AMOUNT_MSG = "本次放款非满额动支不支持使用该优惠券";
    public static String COUPON_DISABLED_MAX_AMOUNT_CODE = "1005";

    public static String COUPON_DISABLED_BIZ_TYPES_MSG = "本次放款业务类型不支持使用该优惠券";
    public static String COUPON_DISABLED_BIZ_TYPES_CODE = "1006";

    public static String COUPON_DISABLED_CUSTOM_RATE_MSG = "本次放款利率不支持使用该优惠券";
    public static String COUPON_DISABLED_CUSTOM_RATE_CODE = "1007";

    public static String COUPON_DISABLED_BY_COUPONID_MSG = "此优惠券不可用";
    public static String COUPON_DISABLED_BY_COUPONID_CODE = "1008";

    public static String COUPON_DISABLED_BY_STATUS_MSG = "此优惠券状态不可用";
    public static String COUPON_DISABLED_BY_STATUS_CODE = "1009";

    public static final String DCP_SUPPORT_MERCHANT_ALL = "ALL";


    public static final String MALL_PAY_RANGE_GOODS = "GOODS";

    public static final String MALL_PAY_RANGE_PAGE = "PAGE";

    public static final String REPAY_INTEREST_DISCOUNT = "REPAY_INTEREST_DISCOUNT";

    public static final String COUPONFRONT_COUPON_FILTER = "00002";

    public static final String COUPONS =  "coupons";


    public static final Set<String> DISABLED_STATUS_SET = Sets.newHashSet(
            CouponStatus.USED.name(),
            CouponStatus.EXPIRED.name(),
            CouponStatus.LOCKED.name(),
            CouponStatus.DISABLED.name()
    );
}
