package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Date:2018/11/20
 * Time:下午6:00
 *
 * @author:lilongsheng
 */
@Getter
@AllArgsConstructor
public enum ChargeOffStatusEnum {
    CHARGE_OFF_SUCCESS("销账成功"), // 销账成功
    CHARGE_OFF_FAIL("销账失败"), // 销账失败
    CHARGING_OFF("销账中"), // 销账中

    /*
     * 人工销账
     * 最后一次销账为人工销账
     * */
    MANUAL_CHARGE_OFF("人工销账"),
    /*
     * 人工退款
     * 最后一次退款为人工退款
     * */
    MANUAL_REFUND("人工退款"),
    /*
     * 系统销账
     * 最后一次销账为系统销账
     * */
    SYSTEM_CHARGE_OFF("系统销账"),
    /*
     * 系统退款
     * 最后一次退款为系统退款
     * */
    SYSTEM_REFUND("系统退款"),

    /**
     * 处理中
     */
    PROCESSING("处理中");

    private String desc;
}
