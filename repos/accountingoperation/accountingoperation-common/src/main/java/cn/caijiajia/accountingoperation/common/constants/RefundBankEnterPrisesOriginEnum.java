package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 银企退款来源
 */
@Getter
@AllArgsConstructor
public enum RefundBankEnterPrisesOriginEnum {

    AUTO_REFUND( "自动退款"),
    CHARGE_REFUND("挂账退款"),
    ;

    private String desc;
}
