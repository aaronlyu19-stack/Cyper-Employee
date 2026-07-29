package cn.caijiajia.hbloandeal.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 应还费项类型枚举
 *
 * @author 陈敬轩
 * @date 2025/3/11 13:50
 */
@AllArgsConstructor
@Getter
public enum FeeTypeEnum {

    PRINCIPAL("principal", "本金", "principal"),
    INTEREST("interest","罚息","interest"),
    PREPAYMENT_FEE("prepaymentFee","提前结清手续费","earlySettleFee"),
    FEE("fee","利息","fee"),
    WARRANTY_FEE("warrantyFee","担保费","warrantyFee"),
    AMC_FEE("amcFee","AMC费","amcFee");

    //费项编码
    private final String code;

    //费项参考描述
    private final String desc;

    //费项别名
    private final String aliseFeeName;



        /**
     * 根据费用别名获取对应的费用类型枚举
     *
     * @param aliasFeeName 费用别名
     * @return 匹配的费用类型枚举，如果未找到则返回null
     */
    public static FeeTypeEnum getByAliasFeeName(String aliasFeeName) {
        // 遍历所有费用类型枚举值，查找匹配的别名
        for (FeeTypeEnum feeTypeEnum : FeeTypeEnum.values()) {
            if (feeTypeEnum.getAliseFeeName().equals(aliasFeeName)) {
                return feeTypeEnum;
            }
        }
        return null;
    }

}
