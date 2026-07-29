package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum  ReconciliationTypeEnum {
    ACCOUNT_CHARGE_UP_ON_PUBLIC("对公对账", "ACCOUNT_CHARGE_UP_ON_PUBLIC"),
    ACCOUNT_CHARGE_UP_ON_PRIVATE("非对公对账", "ACCOUNT_CHARGE_UP_ON_PRIVATE"),
    ACCOUNT_CHARGE_OFF("销帐对账","ACCOUNT_CHARGE_OFF");
    private String name;
    private String bizName;
}
