package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

/**
 * @author 黄昊
 * @date 2024/6/18 3:25 PM
 */
@Getter
public enum CouponFilterCheckTipsEnum {


    // 优惠券校验提示
    BANK_SUPPORT("1001", "本次放款合作方不支持使用该优惠券", null),
    LEND_AMOUNT("10021", "本次放款金额不支持使用该优惠券", "amountFailMsg"),
    LEND_AMOUNT_MAX("10022", "本次放款金额不支持使用该优惠券", "amountFailMsgByMaxCoupon"),
    LEND_AMOUNT_MIN("10023", "本次放款金额不支持使用该优惠券", "amountFailMsgByMinCoupon"),
    LEND_STAGE("10031", "本次放款分期不支持使用该优惠券", "stageFailMsg"),
    LEND_STAGE_ONE("10032", "本次放款分期不支持使用该优惠券", "stageFailMsgByOneStageCoupon"),
    LEND_STAGE_MAX("1003", "本次放款分期不支持使用该优惠券", null),
    LEND_STAGE_MIN("1003", "本次放款分期不支持使用该优惠券", null),
    FIRST_LOAN("1004", "本次放款非首次借款不支持使用该优惠券", null),
    FULL_MINUS("10051", "本次放款非满额动支不支持使用该优惠券", "fullMinusFailMsg"),
    BIZ_TYPES("1006", "本次放款业务类型不支持使用该优惠券", null),
    RATIO_LIMIT("1007", "本次放款利率不支持使用该优惠券", null),
    DEFAULT("1008", "此优惠券不可用", null),
    ;

    CouponFilterCheckTipsEnum(String code, String defaultMsg, String configKey) {
        this.code = code;
        this.defaultMsg = defaultMsg;
        this.configKey = configKey;
    }

    /**
     * 编码
     */
    private final String code;

    /**
     * 默认话术
     */
    private final String defaultMsg;

    /**
     * 配置话术map中的key
     */
    private final String configKey;

}
