package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 银企退款类型
 */
@Getter
@AllArgsConstructor
public enum RefundBankEnterPrisesTypeEnum {

    ORIGIN( "原路退回"),
    BACK_CHANNEL("备用通道"),
    ;

    private String desc;
}
