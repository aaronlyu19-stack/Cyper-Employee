package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ContractSignEnum {
    /**
     * 放款失败需要回灌
     */
    LEND_FAIL_RECHARGE("授信成功放款失败需要回灌"),
    /**
     * 放款失败无需回灌
     */
    LEND_FAIL_NO_RECHARGE("放款失败无需回灌");

    private String desc;
}
