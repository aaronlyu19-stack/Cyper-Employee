package cn.caijiajia.paymentengine.wrapper.payment;

import cn.caijiajia.payment.common.constant.TransType;
import lombok.*;

/**
 * @description 关单请求
 *
 * @date 2021-10-22
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloseTradeRequestWrapper {
    /**
     * 业务类型下 - 申请流水号
     */
    private String bizSerial;

    /**
     * 业务类型
     */
    private String transType;

}
