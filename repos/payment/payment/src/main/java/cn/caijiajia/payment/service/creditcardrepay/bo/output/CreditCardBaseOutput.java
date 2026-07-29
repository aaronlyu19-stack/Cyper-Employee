package cn.caijiajia.payment.service.creditcardrepay.bo.output;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 平安壹钱包协议支付签约
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardBaseOutput {
    /**
     * 响应状态
     */
    private TransResultStatus status;
    /**
     * 响应编码，可为null
     */
    private String respCode;
    /**
     * 响应描述，可为null
     */
    private String respMsg;

    /**
     * 响应描述信息，开发专用，不可进行业务解析，可为null
     */
    private Object developMsg;
}
