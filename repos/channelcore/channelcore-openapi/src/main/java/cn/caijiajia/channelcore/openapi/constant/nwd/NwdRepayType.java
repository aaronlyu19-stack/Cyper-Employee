
package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 还款类型
 * 1:当期还款
 * 2:提前结清
 * 3.逾期还款
 */
@Getter
@AllArgsConstructor
public enum NwdRepayType {
    /**
     * SINGLE："按期顺序还款试算",PAYOFF："提前结清",OVERDUE："逾期还款"
     */
    SINGLE(1, "按期顺序还款试算"),
    /**
     * 提前结清
     */
    PAYOFF(2, "提前结清"),
    /**
     * 逾期还款
     */
    OVERDUE(3, "逾期还款");
    private final Integer code;
    private final String msg;

    /**
     * 内部还款类型转换为你我贷还款类型枚举
     * @param repayType repayType
     * @return 你我贷还款类型
     */
    public static Integer getNwdRepayType(String repayType){
        if(PAYOFF.name().equals(repayType)){
            return PAYOFF.getCode();
        }
        return SINGLE.getCode();
    }
}
