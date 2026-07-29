package cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 交易类型
 */
@Getter
@AllArgsConstructor
public enum TradeTypeEnum {

    // 交易类型，ORDER-订单，STMT-账单
    ORDER("订单"),
    STMT("账单"),
    ;

    private String desc;

}
