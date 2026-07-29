package cn.caijiajia.customercenter.base.enums;

import lombok.Getter;

import java.util.Objects;

/**
 * 收入枚举
 *
 * @author weiguangshuai
 * @date 2024/8/14
 */
@Getter
public enum IncomeEnum {

    BELOW_ONE_THOUSAND("1千以下", 0, 1000),

    ONE_THOUSAND_THREE_THOUSAND("1千-3千", 1000, 3000),

    THREE_THOUSAND_FIVE_THOUSAND("3千-5千", 3000, 5000),

    FIVE_THOUSAND_TEN_THOUSAND("5千-1万", 5000, 10000),

    TEN_THOUSAND_TWENTY_THOUSAND("1万-2万", 10000, 20000),

    MORE_THAN_TWENTY_THOUSAND("2万以上", 20000, null);

    // 描述
    private final String desc;
    // 收入下限，单位元
    private final Integer incomeLowerLimit;
    // 收入上限，单位元
    private final Integer incomeUpperLimit;

    IncomeEnum(String desc, Integer incomeLowerLimit, Integer incomeUpperLimit) {
        this.desc = desc;
        this.incomeLowerLimit = incomeLowerLimit;
        this.incomeUpperLimit = incomeUpperLimit;
    }

    /**
     * 根据描述获取枚举（模糊匹配）
     *
     * @param desc 描述（可部分匹配）
     * @return 枚举，如果未找到或参数为null则返回null
     */
    public static IncomeEnum getByDesc(String desc) {
        if (Objects.isNull(desc)) {
            return null;
        }
        for (IncomeEnum incomeEnum : IncomeEnum.values()) {
            if (incomeEnum.getDesc().contains(desc)) {
                return incomeEnum;
            }
        }
        return null;
    }

    /**
     * 根据收入范围获取描述（精确匹配）
     *
     * @param incomeLowerLimit 收入下限，单位元，不能为null
     * @param incomeUpperLimit 收入上限，单位元，可以为null（表示无上限，如"2万以上"）
     * @return 收入范围描述，如果未找到匹配或下限参数为null则返回null
     */
    public static String getDescByIncomeRange(Integer incomeLowerLimit, Integer incomeUpperLimit) {
        if (incomeLowerLimit == null) {
            return null;
        }

        for (IncomeEnum incomeEnum : IncomeEnum.values()) {
            if (Objects.equals(incomeEnum.getIncomeLowerLimit(), incomeLowerLimit) &&
                    Objects.equals(incomeEnum.getIncomeUpperLimit(), incomeUpperLimit)) {
                return incomeEnum.getDesc();
            }
        }
        return null;
    }




}
