package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 协议回灌类型枚举类
 */
@Getter
@AllArgsConstructor
public enum ContractRechargeEnum {

    //协议回灌类型
    RECHARGE_BY_DIF("1","通过订单号或OSS文件执行回灌"),

    RECHARGE_BY_DAY("2","日常增量协议回灌");

    /**
     * 码值
     */
    private final String code;

    /**
     * 描述信息
     */
    private final String msg;
}
