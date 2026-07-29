package cn.caijiajia.fundcore.enums.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created by huangshimin on 2024/1/26.
 */
@Getter
@AllArgsConstructor
public enum CreditHandlerType {


    CREDIT_INFO_SNAPSHOT("授信快照"),
    CREDIT_FAILED("授信失败"),
    CREDIT_SUCCESS("授信成功"),
    CREDIT_CHANGE("授信信息变更"),

    ;


    private String msg;
}
