package cn.caijiajia.payment.bo.bizflow;

import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 代付交易
 *
 * @author GengZhuozhuo
 * @date 2020-07-14
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MerchPayBo {

    /**
     * 代付请求参数
     */
    private MerchPayForm merchPayForm;

    /**
     * 订单表流水
     */
    private String transSerial;

    private String merchSerial;

    private Boolean cmbcV2;

}
