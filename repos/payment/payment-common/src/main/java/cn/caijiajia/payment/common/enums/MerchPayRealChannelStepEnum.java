package cn.caijiajia.payment.common.enums;

import lombok.Getter;

@Getter
public enum MerchPayRealChannelStepEnum {
    APPLY("申请"),
    APPLY_MERGE("合并出款"),
    APPLY_AGENT("直接代发代扣"),
    APPLY_DIRECT("直接支付"),
    APPLY_CLOUD("云账户代付"),

    QUERY("查询"),
    MERGE_QUERY("合并出款结果查询"),
    AGENT_QUERY("直接代发代扣结果查询"),
    DIRECT_QUERY("直接支付结果查询"),
    CLOUD_QUERY("云账户代付结果查询"),

    QUERY_ACCOUNT_BALANCE("查询账户余额"),
    OPEN_ACCOUNT("开户"),
    APPLY_ALIPAY("支付宝代付申请"),
    QUERY_ALIPAY("支付宝代付结果查询"),
    GET_CONTRACT_INFO("获取协议信息"),
    GET_ACCOUNT_TRANS_INFO("查询账户交易信息"),
    REFUND_APPLY("退款申请"),
    REFUND_QUERY("退款结果查询"),
    JOINT_APPLY("联合代付申请"),
    JOINT_QUERY("联合代付结果查询"),

    ;

    /**
     * 步骤描述
     */
    private String desc;

    MerchPayRealChannelStepEnum(String desc) {
        this.desc = desc;
    }
}
