package cn.caijiajia.accountingoperation.common.msg;

import lombok.Data;

@Data
public class SendRepaySmsMsg {

    /**
     * 触达消息
     */
    private String trigger;

    /**
     * 对于不存在uid，需要发短信的场景，可以使用 00000000-0000-0000-0000-000000000000 作为uid，使用recMobile参数
     */
    private String uid;

    /**
     * 对于不存在uid，需要发短信的场景，可以使用 00000000-0000-0000-0000-000000000000 作为uid，使用recMobile参数
     */
//    private String recMobile;

    /**
     * 预约还款金额
     */
    private Integer money;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 链接地址
     */
    private String url;



}
