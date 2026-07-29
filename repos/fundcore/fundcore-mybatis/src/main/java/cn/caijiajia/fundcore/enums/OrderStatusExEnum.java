package cn.caijiajia.fundcore.enums;

/**
 * 订单状态枚举值
 *
 * @Author wangjingyuan
 * @Date 2019-09-20 17:34
 * @Version 1.0
 **/
public enum OrderStatusExEnum {

    // 已创建
    CREATED,
    // 已放款
    LENDING,
    // 失败
    FAILED,
    // 未知
    UNKNOWN,
    // 结清
    PAY_OFF,
    // 提现失败
    FAILED_WITHDRAW

}
