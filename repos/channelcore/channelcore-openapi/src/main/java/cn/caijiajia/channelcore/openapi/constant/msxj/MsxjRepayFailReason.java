package cn.caijiajia.channelcore.openapi.constant.msxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款失败原因
 *
 * @author wuxiaoxing
 * @date 2024/5/30 11:36
 */
@Getter
@AllArgsConstructor
public enum MsxjRepayFailReason {

    RFR_G180("G180", "当前在批扣时间内，暂不允许发起还款，请稍后再试"),
    RFR_G114("G114", "请勿重复提交"),
    RFR_G106("G106", "银行卡账户余额不足，请更换银行卡支付"),
    RFR_G103("G103", "银行卡、身份证或银行预留手机号信息不一致，请核对后重试"),
    RFR_G104("G104", "您的银行卡状态异常,请换卡后重试"),
    RFR_G105("G105", "开户行信息错误,请核对后重新输入"),
    RFR_G109("G109", "银行卡已解绑，请重新绑定"),
    RFR_G110("G110", "系统繁忙，请稍后再试"),
    RFR_G115("G115", "超过银行单日支付总额限制，请明天或换卡后重试"),
    RFR_G116("G116", "您的银行卡暂不支持该业务，请换卡后重试"),
    RFR_G119("G119", "银行卡已达单日最大交易失败次数，请明天或换卡后重试"),
    RFR_G120("G120", "银行卡已达单日最大交易次数，请明天或换卡后重试."),
    RFR_G130("G130", "扣款金额或次数受限，交易失败"),
    RFR_G002("G002", "交易失败"),
    RFR_GG01("GG01", "提前结清试算失败"),
    RFR_G003("G003", "验证码输入错误"),
    RFR_G004("G004", "验证码过期失败");

    private final String code;
    private final String msg;
}
