package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 银企退款来源
 */
@Getter
@AllArgsConstructor
public enum RefundChannelEnum {

    TRIPARTITE_PAYMENT( "三方代付"),
    BANKS_ENTERPRISES("银企退款"),
    ;

    private String desc;
}
