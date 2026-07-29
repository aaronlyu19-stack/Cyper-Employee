package cn.caijiajia.repayengine.common.enums;

import lombok.Getter;

/**
 * @description: 扣款单金额类型，和配置repayengine_deduct_amt_type_config中对应el表达式的元素保持一致
 * @author: wuqingwu
 * @create: 2024/04/07 17:56
 */
@Getter
public enum DeductBillAmtTypeEnum {

    CUSTOMER_TOTAL("对客总应收金额"),
    FUND_TOTAL("资方应收金额"),
    PRINCIPAL_TOTAL("总本金"),
    FEE_TOTAL("总利息"),
    WARRANTY_FEE("担保费"),
    WARRANTY_FEE_IN("保1"),
    EARLY_SETTLE_FEE("提前结清手续费"),
    PRE_DEDUCT_AMT("前序扣款单总金额");

    @Getter
    private String caption;

    DeductBillAmtTypeEnum(String caption) {
        this.caption = caption;
    }
}
