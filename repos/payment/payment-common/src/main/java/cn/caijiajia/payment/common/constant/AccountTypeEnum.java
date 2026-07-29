package cn.caijiajia.payment.common.constant;

import lombok.Getter;

/**
 * Created by chencheng on 2017/11/7.
 */
public enum AccountTypeEnum {
    TO_P("对私"),
    TO_C("对公");

    @Getter
    private String msg;

    AccountTypeEnum(String msg) {
    }
}
