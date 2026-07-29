package cn.sunline.cls.base.facility.message.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author zfl
 * @date 2025/5/15 10:26
 */
@Getter
@AllArgsConstructor
public enum LoanChangeMsgEvent {

    /**
     * 放款入账冲销
     */
    ORDER_LEND_REVERSE("放款入账冲销"),


    /**
     * 调账
     */
    ADJUST("调账"),



    /**
     * 出让打标
     */
    SOLD("出让打标"),

    /**
     * 出让结清
     */
    SOLD_PAY_OFF("出让结清"),


    /**
     * 逾期结转
     */
    SHIFT_EXCEED_STATUS("逾期结转"),

    /**
     * 订单重建
     */
    LOAN_REBUILD("订单重建"),
    ;


    private String desc;
}
