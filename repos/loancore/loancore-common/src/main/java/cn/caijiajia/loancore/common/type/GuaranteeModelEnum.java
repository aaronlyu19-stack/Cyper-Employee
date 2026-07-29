package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 担保模式
 * @author zfl
 * @date 2023/6/20 16:43
 */
@Getter
@AllArgsConstructor
public enum
GuaranteeModelEnum {
    INDEPENDENT("独立担保"),
    INDEPENDENT_B("独立担保-B"),
    UNION("联合担保");
    private final String desc;

    /**
     * 担保类型转换
     * @param guaranteeType 担保类型
     * @return GuaranteeModelEnum
     */
    public static GuaranteeModelEnum valueFrom(GuaranteeType guaranteeType) {
        if (guaranteeType == null) {
            return null;
        }
        switch (guaranteeType) {
            case INDEPENDENT:
                return INDEPENDENT;
            case INDEPENDENT_B:
                return INDEPENDENT_B;
            case UNION:
                return UNION;
            default:
                return null;
        }
    }
}