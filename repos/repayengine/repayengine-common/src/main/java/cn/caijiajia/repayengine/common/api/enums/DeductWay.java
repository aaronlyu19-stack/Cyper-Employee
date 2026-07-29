package cn.caijiajia.repayengine.common.api.enums;

import lombok.Getter;

/**
 * 扣款方式枚举
 * <p>
 * 定义系统中支持的扣款方式类型
 * </p>
 *
 * @author wuqingwu
 * @since 2024/10/10
 */
public enum DeductWay {

    /** 三方支付扣款 */
    THIRD_PAY_DEDUCT("三方支付扣款"),

    /** 小贷扣款 */
    XD_DEDUCT("小贷扣款"),

    /** 合作方扣款 */
    PARTNER_DEDUCT("合作方扣款"),

    /** 线下还款 */
    OFFLINE_PAY("线下还款");

    @Getter
    private final String caption;

    DeductWay(String caption) {
        this.caption = caption;
    }
}
