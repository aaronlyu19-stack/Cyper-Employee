package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum BindCardErrorEnum {

    TIME_OUT("系统忙不过来"),
    NO_TRY_PROC("请先鉴权银行卡"),
    USER_STATUS_UNABLE("该用户不可绑卡"),
    V_CODE_ERROR("验证码输入有误"),
    CARD_INVALID("您当前使用的储蓄卡未通过验证，请更换储蓄卡重试"),
    BANK_INVALID("您当前使用的储蓄卡开户行不支持，请更换储蓄卡重试"),
    MOBILE_ERROR("银行卡预留手机号有误");

    @Getter
    private String errorMsg;
}
