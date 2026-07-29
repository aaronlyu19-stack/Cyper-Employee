package cn.caijiajia.payment.common.constant;

import lombok.Getter;

public enum PayeeAccountTypeEnum {
    HB("还呗内部账号，card 系统中可查到卡信息"),
    EXTERNAL("外部卡，card 系统中不存在卡信息");

    @Getter
    private String msg;

    PayeeAccountTypeEnum(String msg) {
    }
}
