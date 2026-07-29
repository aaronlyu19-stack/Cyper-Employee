package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum IncomeTypeEnum {

    /**
     * 入账试算枚举
     */
    SYNC_WITH_BANK("资方回灌"),
    CALCULATE_BY_AMOUNT("根据金额试算"),
    CALCULATE_SELF("算费计算,默认方式")
    ;


    private String desc;
}
