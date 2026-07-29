package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * @Auther: huxueqiang
 * @Date: 2019/5/22 17:34
 * @Description:
 */
public enum MonitorStepEnum {

    USER_LEND_DATA("获取借款信息"),
    LEND_SCHEME("试算"),
    USER_CARDS("获取卡信息"),
    LEND_SUBMIT("提交借款"),
    SEND_VCODE("放款动码"),
    LEND_CONFIRM("确认借款"),

    CREATE_ORDER("创建订单"),
    REDEEM_COUPON("回销优惠券"),
    LOAN_AUDIT("风控审核"),
    AUDIT_RESULT("风控审核结果"),

    NOTIFY_LEND("发送资方放款"),
    SYNC_STATUS("同步放款状态"),

    ORDER_RESULT("订单终态"),
    ;

    @Getter
    private String caption;

    MonitorStepEnum(String caption) {
        this.caption = caption;
    }

}
