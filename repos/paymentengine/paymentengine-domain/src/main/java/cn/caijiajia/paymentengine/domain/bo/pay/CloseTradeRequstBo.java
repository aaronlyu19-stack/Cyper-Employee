package cn.caijiajia.paymentengine.domain.bo.pay;

import cn.caijiajia.paymentengine.domain.bo.consumer.PayNotifyMessageBo;
import lombok.*;

/**
 * @description 交易关闭
 * @autor GengZhuozhuo
 * @date 2021-10-22
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloseTradeRequstBo {

    /**
     * 交易类型下的申请流水号
     */
    private String bizSerial;

    /**
     * 交易类型
     */
    private String transType;

    /**
     * 服务名称 todo 后续如果 paymentengine 关单操作对应多个下游系统，可通过 CloseTradeRequstBo.appName 做扩展
     */
    private String appName;

    public static CloseTradeRequstBo payNotifyMessage2CloseTradeRequest(PayNotifyMessageBo payNotifyMessageBo) {
        CloseTradeRequstBo closeTradeRequstBo = new CloseTradeRequstBo();

        closeTradeRequstBo.setBizSerial(payNotifyMessageBo.getBizSerial());
        closeTradeRequstBo.setTransType(payNotifyMessageBo.getTransType());
        closeTradeRequstBo.setAppName(payNotifyMessageBo.getAppName());

        return closeTradeRequstBo;
    }

}
