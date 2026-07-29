package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 信用卡还款交易结果
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardRepayResultReq {
    /**
     * 商户请求还款流水号
     */
    private String reqSerial;
    /**
     * 商户id
     */
    private String merchantId;
}
