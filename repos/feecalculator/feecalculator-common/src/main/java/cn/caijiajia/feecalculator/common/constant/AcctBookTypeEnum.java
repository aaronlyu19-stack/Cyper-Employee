package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author Lu Jie
 * @desc 计算类型枚举类
 * @date 2019-04-08 14:45:54
 * /**
 * 计算类型:
 * 3.1-摊销担保负债收入
 * 3.2-摊销递延贷后收入
 * 4.1-(小贷/信托)利息计提
 * 5.1-小贷本金坏账准备
 * 5.2-小贷利息坏账准备
 * 5.3-信托本金坏账准备
 * 5.4-信托利息坏账准备
 * 7.1-(美国助贷）复核担保负债
 * 7.2-(美国助贷）核销担保负债
 * 7.3-(美国助贷）计提合同资产坏账准备
 * 7.4-(美国助贷）核销合同资产坏账准备
 * 8.1-核销小贷本金坏账准备
 * 8.2-核销小贷利息坏账准备
 * 8.3-（中国助贷）核销代偿款坏账准备
 * 8.4-（美国助贷）核销担保负债
 * 8.5-（美国助贷）核销合同资产坏账准备
 * 8.6-（美国信托）核销信托本金坏账准备
 * 8.7-（美国信托）核销信托利息坏账准备
 */

/**
 * 计算类型:
 * 3.1-摊销担保负债收入
 * 3.2-摊销递延贷后收入
 * 4.1-(小贷/信托)利息计提
 * 5.1-小贷本金坏账准备
 * 5.2-小贷利息坏账准备
 * 5.3-信托本金坏账准备
 * 5.4-信托利息坏账准备
 * 7.1-(美国助贷）复核担保负债
 * 7.2-(美国助贷）核销担保负债
 * 7.3-(美国助贷）计提合同资产坏账准备
 * 7.4-(美国助贷）核销合同资产坏账准备
 * 8.1-核销小贷本金坏账准备
 * 8.2-核销小贷利息坏账准备
 * 8.3-（中国助贷）核销代偿款坏账准备
 * 8.4-（美国助贷）核销担保负债
 * 8.5-（美国助贷）核销合同资产坏账准备
 * 8.6-（美国信托）核销信托本金坏账准备
 * 8.7-（美国信托）核销信托利息坏账准备
 */

@Getter
@AllArgsConstructor
public enum AcctBookTypeEnum {
    LIABILITY("liability", "（美国助贷）担保负债"),
    DEFERRED("deferred", "递延贷后收入"),
    PRINCIPLE_BAD_DEBT("principle_bad_debt", "小贷本金坏账准备/（美国信托）本金坏账准备"),
    INTEREST_BAD_DEBT("interest_bad_debt", "小贷利息坏账准备/（美国信托）利息坏账准备"),
    ACCRUED_INTEREST("accrued_interest", "小贷计提利息/（美国信托）信托计提利息"),
    ASSETS("assets", "（美国助贷）合同资产坏账准备");
    private String code;

    private String value;


    /**
     * code-Enum
     */
    public static AcctBookTypeEnum fromCode(final String code) {
        for (AcctBookTypeEnum each : AcctBookTypeEnum.values()) {
            if (each.code.equals(code)) {
                return each;
            }
        }

        return null;
    }

    /**
     * value-Enum
     */
    public static AcctBookTypeEnum fromValue(final String value) {
        for (AcctBookTypeEnum each : AcctBookTypeEnum.values()) {
            if (each.value.equals(value)) {
                return each;
            }
        }

        return null;
    }
}
