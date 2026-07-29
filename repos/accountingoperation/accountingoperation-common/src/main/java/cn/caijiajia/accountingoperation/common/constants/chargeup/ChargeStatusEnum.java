package cn.caijiajia.accountingoperation.common.constants.chargeup;

import lombok.Getter;

/**
 * 挂账流水状态枚举
 *
 * @author: wuqingwu
 * @create: 2025/10/14 15:00
 */
@Getter
public enum ChargeStatusEnum {

    /*
     * 挂账中
     * 溢缴款金额不为0时的状态
     */
    CHARGING_UP("挂账成功"),
    /*
     * 删除
     * 挂账记录删除
     */
    CHARGE_UP_DELETED("删除"),
    /*
     * 取消
     * 取消一批挂账记录
     */
    CHARGE_UP_CANCELED("取消"),
    /*
     * 修改中（置灰）
     * 正在修改一个挂账记录
     */
    CHARGE_UP_EDITING("修改中"),

    /*
     * 挂账记录正在被处理（置灰）
     * 正在修改一个挂账记录
     */
    CHARGE_UP_DOING("挂账处理中"),

    /**
     * 销账处理中
     */
    CHARGE_OFF_DOING("销账处理中"),


    /**
     * 退款处理中
     */
    REFUND_DOING("退款处理中"),

    /**
     * 销账成功
     */
    CHARGE_OFF_SUCCESS("销账成功"),
    /**
     * 销账失败
     */
    CHARGE_OFF_FAIL("销账失败"),
    /**
     * 销账中
     */
    CHARGING_OFF("销账中"),

    /*
     * 人工销账
     * 最后一次销账为人工销账
     */
    MANUAL_CHARGE_OFF("人工销账"),
    /*
     * 人工退款
     * 最后一次退款为人工退款
     */
    MANUAL_REFUND("人工退款"),
    /*
     * 系统销账
     * 最后一次销账为系统销账
     */
    SYSTEM_CHARGE_OFF("系统销账"),
    /*
     * 系统退款
     * 最后一次退款为系统退款
     */
    SYSTEM_REFUND("系统退款"),
    /**
     * 处理中
     */
    PROCESSING("处理中");

    /**
     * 描述
     */
    private String desc;

    ChargeStatusEnum(String desc) {
        this.desc = desc;
    }
}
