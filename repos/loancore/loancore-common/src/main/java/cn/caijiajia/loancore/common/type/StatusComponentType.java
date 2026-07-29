package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/8/26 1:45 PM
 */
@AllArgsConstructor
@Getter
public enum StatusComponentType {

    OUT_ACCOUNT_STATUS("出账状态"),
    COMPENSATE_STATUS("代偿状态"),
    BUYBACK_STATUS("回购状态"),
    CUT_OVER_DUE_STATUS("逾期状态"),
    P("打标-过程表"),
    H("打标-处置表"),
    W("打标-核销表"),
    O("打标-获取表"),
    ;

    private final String desc;

    /**
     * 根据字符串获取枚举
     * @param str str
     * @return    对应枚举，不存在时返空
     */
    public static StatusComponentType valueFrom(String str){
        for (StatusComponentType value : values()) {
            if (value.name().equals(str)) {
                return value;
            }
        }
        return null;
    }
}
