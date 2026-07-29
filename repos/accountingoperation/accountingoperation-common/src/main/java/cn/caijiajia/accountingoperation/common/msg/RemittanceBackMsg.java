package cn.caijiajia.accountingoperation.common.msg;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 退汇通知消息
 * create by fuxiaofei
 * at 2021/9/6 2:30 下午
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemittanceBackMsg {

    /**
     * uid
     */
    private String uid;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 渠道
     */
    private String channel;

}