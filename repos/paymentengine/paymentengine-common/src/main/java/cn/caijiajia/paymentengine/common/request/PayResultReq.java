package cn.caijiajia.paymentengine.common.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @create 2019-02-12 15:18
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayResultReq {
    private String bizSerial;
    private String submitTradeNo;
}
