package cn.caijiajia.payment.service.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ChannelRouterConstants
 *
 * @author kancy
 * @date 2020/11/12 23:46
 */
@Getter
@AllArgsConstructor
public enum ChannelRouterDecisionCodeEnum {

    /**
     * 成功
     */
    SUCCESS("0000", "成功"),
    /**
     * 无匹配渠道
     */
    NOT_FOUND_CHANNEL("0001", "无匹配渠道"),
    /**
     * 参数不合法
     */
    INVALID_PARAM("1001", "参数不合法"),
    /**
     * 银行状态不可用
     */
    BANK_NOT_AVAILABLE("1002", "银行状态不可用"),
    /**
     * 该银行不支持验卡
     */
    BANK_NOT_SUPPORT_VALIDATION_CARD("1003", "该银行不支持验卡"),
    /**
     * 该银行不支持协议签约
     */
    BANK_NOT_SUPPORT_CONTRACT_SIGN("1003", "该银行不支持协议签约"),
    /**
     * 该银行不支持支付
     */
    BANK_NOT_SUPPORT_PAY("1003", "该银行不支持支付"),
    /**
     * 未知
     */
    UNKNOWN("9999", "未知"),
    ;

    /**
     * code
     */
    private final String code;

    /**
     * message
     */
    private final String message;
}
