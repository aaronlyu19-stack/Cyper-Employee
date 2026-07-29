package cn.caijiajia.channelcore.difference.tckj.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 绑卡错误码
 * 01: 输入手机号与预留手机号不一致，请核实后再操作
 * 02: 签约身份证已过期，请联系发卡行
 * 03: 输入信息与签约信息不符，请核实后再操作
 * 04: 该卡状态异常，请换卡绑定
 * 05: 银行交易出错，请联系客服
 * 06: 发送短信验证码失败，请稍后再试
 * 07: 绑卡失败，请联系客服
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum CardBindError {
    /**
     * 输入手机号与预留手机号不一致
     */
    MOBILE_INCONSISTENT("01", "输入手机号与预留手机号不一致，请核实后再操作"),
    /**
     * 签约身份证已过期
     */
    ID_EXPIRED("02", "签约身份证已过期，请联系发卡行"),
    /**
     * 输入信息与签约信息不符
     */
    PARAM_INCONSISTENT("03", "输入信息与签约信息不符，请核实后再操作"),
    /**
     * 该卡状态异常
     */
    CARD_STATUS_ERROR("04", "该卡状态异常，请换卡绑定"),
    /**
     * 输入信息与签约信息不符
     */
    BANK_TRANS_ERROR("05", "银行交易出错，请联系客服"),
    /**
     * 发送短信验证码失败
     */
    SEND_VERIFICATION_CODE_ERROR("06", "发送短信验证码失败，请稍后再试"),
    /**
     * 绑卡失败
     */
    BIND_ERROR("07", "绑卡失败，请联系客服"),
    ;
    private final String code;
    private final String msg;

}
