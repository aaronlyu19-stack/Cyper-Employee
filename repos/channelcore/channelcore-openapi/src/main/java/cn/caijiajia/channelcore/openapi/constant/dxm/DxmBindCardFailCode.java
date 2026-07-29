package cn.caijiajia.channelcore.openapi.constant.dxm;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/8/3 14:42
 */
@Getter
@AllArgsConstructor
public enum DxmBindCardFailCode {
    B0001("银行系统维护中"),
    B0002("银行系统异常，请稍后重试"),
    B0003("验证短信验证码失败，请重新获取短信验证码"),
    B0004("手机号验证失败"),
    B0005("姓名验证失败"),
    B0006("身份证验证失败"),
    B0007("卡类型不符"),
    B0008("银行系统鉴权失败"),
    B0009("银行卡没有预留手机号或预留手机号错误，请去银行柜台完善银行卡（手机号）信息"),
    B0010("银行卡预留证件已过期,需要拿新的证件(在有效期内的)去银行处理"),
    ;

    private final String msg;
}
