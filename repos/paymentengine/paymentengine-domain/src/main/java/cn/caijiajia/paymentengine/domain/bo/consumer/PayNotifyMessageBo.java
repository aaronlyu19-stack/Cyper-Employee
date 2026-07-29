package cn.caijiajia.paymentengine.domain.bo.consumer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @description 支付消息通知
 * @date 2021-10-22
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PayNotifyMessageBo {

    /**
     * 支付状态-取消
     */
    public static final String PAY_NOTIFY_MESS_STATUS_CANCEL = "cancel";

    /**
     * 交易类型
     */
    private String transType;

    /**
     * 交易流水号
     */
    private String bizSerial;

    /**
     * 交易状态
     */
    private String status;

    /**
     * 服务名称
     */
    private String appName;

}
