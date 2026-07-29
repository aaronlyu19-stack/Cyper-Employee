package cn.caijiajia.payment.service.creditcardrepay.bo.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 信用卡还款交易
 *
 * @author liMingLiang
 * @date 2019-12-05
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardSignCardInfoOutput {

    /**
     * 是否已签约，不为 null
     */
    private Boolean signed;

    /**
     * 响应描述，可为 null
     */
    private String respMsg;
}
