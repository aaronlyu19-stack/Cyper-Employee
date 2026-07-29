package cn.caijiajia.fundcore.enums.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author huchen
 */

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum ProDeductEnums {

    BUSINESS_LOAN("小微贷"),
    DS_HUGE_LOAN("直销大额贷"),
    DS_CASH("直销现金分期"),
    CT_NET_EASE("白条"),
    BALANCE_TRANSFER_DS("直销_余额代偿分期"),
    HUGE_LOAN_DS("直销_大额贷"),
    HB_IMPREST("备用金"),
    STORE_PAY("商城交易"),
    FLASH_PAY("闪付交易"),
    DS_BALANCE_TRANSFER("直销余额代偿分期"),
    BALANCE_TRANSFER("余额代偿分期"),
    DS_ZIRU_HUGE_LOAN("数桑大额贷-梓如产品"),
    BALANCE_TRANSFER_ANY_REPAY("余额代偿随借随还"),
    FLASH_PAY_EMPLOYEE("闪付员工贷"),
    CASH_FREE_REPAY("现金分期灵活还款"),
    DS_PANTU_HUGE_LOAN("数桑大额贷-磐途产品"),
    API_ASSET_SELF("自营规则API现金分期"),
    CASH("现金分期"),
    ECOM_PAY("电商支付"),
    CASH_ANY_REPAY("现金分期随借随还"),
    DS_HUGE_LOAN_FREE_REPAY("直销大额贷灵活还款"),
    BALANCE_TRANSFER_FREE_REPAY("余额代偿灵活还款"),
    XIANG_HUAN_JI("享换机"),
    CASH_DS("直销_现金分期"),
    BALANCE_TRANSFER_SUPER("余额代偿提高版"),
    HUGE_LOAN("大额贷"),
    BUSINESS_LOAN_FREE_REPAY("小微贷灵活还款"),
    CASH_SUPER("现金分期提高版");

    private String name;

    public static String convertEnums(String name) {
        for (ProDeductEnums value : values()) {
            if (value.name().equals(name)) {
                return value.getName();
            }
        }
        return name;
    }
}
