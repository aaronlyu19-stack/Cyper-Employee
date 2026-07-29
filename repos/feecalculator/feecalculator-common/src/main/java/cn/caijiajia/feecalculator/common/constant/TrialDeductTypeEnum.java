package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TrialDeductTypeEnum {

    OVER_PAY("溢缴款单"),
    CASH_PAY("银行卡单");

    private String desc;
}
