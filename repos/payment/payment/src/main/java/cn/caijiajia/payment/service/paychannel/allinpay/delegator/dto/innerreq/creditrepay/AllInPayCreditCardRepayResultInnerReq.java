package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.innerreq.creditrepay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

/**
 * @author liMingLiang
 * @date 2019-11-22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement(name = "QTRANSREQ")
public class AllInPayCreditCardRepayResultInnerReq {

    /**
     * 商户代码
     */
    @XmlElement(name = "MERCHANT_ID", required = true)
    private String merchantId;

    /**
     * 要查询的交易流水
     * <p>
     * 也就是原请求交易中的REQ_SN的值
     */
    @XmlElement(name = "QUERY_SN", required = true)
    private String reqNo;

}
