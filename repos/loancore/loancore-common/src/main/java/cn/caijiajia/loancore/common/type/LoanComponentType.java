package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * desc: 订单金额成分
 *
 * @author 1+7
 * @date 2024/8/19 4:40 PM
 */
@AllArgsConstructor
@Getter
public enum LoanComponentType {

    REFUND("应退款值"),

    REFUNDED("实退款值"),

    COMPENSATE_REFUNDED("补偿退款值"),
    ;

    private final String desc;

    public static LoanComponentType getByName(String name) {
        for (LoanComponentType loanComponentType : LoanComponentType.values()) {
            if (loanComponentType.name().equals(name)) {
                return loanComponentType;
            }
        }
        return null;
    }

}
