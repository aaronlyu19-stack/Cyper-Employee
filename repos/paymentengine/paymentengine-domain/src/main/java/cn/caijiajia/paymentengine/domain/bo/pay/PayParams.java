package cn.caijiajia.paymentengine.domain.bo.pay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wuxiaoxing
 * @create 2019-02-13 15:50
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayParams {
    private String payInfo;
    private String payTradeNo;
    private Long amount;
}
