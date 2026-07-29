package cn.caijiajia.accountingoperation.common.msg;

import lombok.*;

@Data
public class SendRepayEmailMsg {

    /**
     * 触达消息
     */
    private String trigger;

    /**
     * uid为"0000-0000-0000-0000",并在参数名为"email"的字段上填写指定邮箱
     */
    private String uid = "0000-0000-0000-0000";

    /**
     * 要发送到制定邮箱地址，多个逗号分开
     */
    private String email;

    /**
     * 日期
     */
    private String data;

    /**
     * 与预约信息匹配不成功的流水数量
     */
    private Integer noMatchNum;

    /**
     * 因转账金额不足无法销账的流水数量
     */
    private Integer noAmountNum;

    /**
     * 链接
     */
    private String url;



}
