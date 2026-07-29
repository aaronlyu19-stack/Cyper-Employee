package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 渠道权益状态
 * @author shaowei.duan
 */
@Getter
@AllArgsConstructor
public enum XykdBenefitStatus {
    /**
     * 开通中
     */
    INIT("UN_EFFECTIVE","WAIT_PAY"),
    /**
     *已开通
     */
    OPEN("EFFECTIVE","PAYOFF"),
    /**
     * 退款中
     */
    REFUNDING("REFUNDING","PAYOFF"),
    /**
     * 已退款
     */
    REFUND("REFUND_ALL","PAYOFF"),
    /**
     * 已关闭
     */
    CLOSED("CANCEL","WAIT_PAY"),
    /**
     * 已过期
     */
    EXPIRED("EXPIRED","PAYOFF"),
    /**
     * 已取消
     */
    CANCEL("CANCEL","WAIT_PAY"),
    ;

    final private String xykdCode;

    final private String xykdTermStatus;

    /**
     * 是否生效后
     *
     * @param code 权益状态
     * @return boolean
     */
    public static boolean isOpened(String code) {
        return OPEN.name().equals(code)
                || REFUNDING.name().equals(code)
                || REFUND.name().equals(code)
                || EXPIRED.name().equals(code)
                ;
    }

    /**
     * 根据枚举值获取渠道枚举
     * @param code 内部枚举值
     * @return 渠道枚举
     */
    public static String valueFromXykdCode(String code) {
        XykdBenefitStatus status = Arrays.stream(XykdBenefitStatus.values())
                .filter(benefit -> benefit.name() .equals(code))
                .findFirst().orElse(null);
        return status == null ? null:status.getXykdCode();
    }

    /**
     * 根据枚举值获取渠道枚举
     * @param code 内部枚举值
     * @return 渠道枚举
     */
    public static String valueFromTermStatus(String code) {
        XykdBenefitStatus status = XykdBenefitStatus.valueFromObject( code);
        if (status == null) {
            return null;
        }
        return status.getXykdTermStatus();
    }

    /**
     * 根据渠道枚举值获取枚举
     * @param code 内部枚举值
     * @return 渠道枚举
     */
    public static XykdBenefitStatus valueFromObject(String code) {
        return Arrays.stream(XykdBenefitStatus.values())
                .filter(benefit -> benefit.name() .equals(code))
                .findFirst().orElse(null);
    }
}
