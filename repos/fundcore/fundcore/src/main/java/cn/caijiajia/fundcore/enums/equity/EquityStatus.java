package cn.caijiajia.fundcore.enums.equity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 *  权益状态 
 *  @auth  ：majc 
 *  @date  ：2025/6/23
 **/
@Getter
@AllArgsConstructor
public enum EquityStatus {

    /**
     * 开通中
     */
    INIT("1", 1),
    /**
     * 已开通
     */
    OPEN("2", 2),
    /**
     * 退款中
     */
    REFUNDING("4", 4),
    /**
     * 已过期
     */
    EXPIRED("3", 3),
    /**
     * 已退款
     */
    REFUND("5", 5),
    /**
     * 已关闭
     */
    CLOSED("6", 5),

    UNKNOWN("99", 0),
    ;

    /**
     * 权益状态
     */
    private String status;

    /**
     * 权益级别
     */
    private int level;

    /**
     * 通过status获取枚举
     * @param status 资方状态
     * @return 枚举
     */
    public static EquityStatus getByStatus(String status) {
        for (EquityStatus equityStatus : EquityStatus.values()) {
            if (equityStatus.status.equals(status)) {
                return equityStatus;
            }
        }
        return null;
    }

}
