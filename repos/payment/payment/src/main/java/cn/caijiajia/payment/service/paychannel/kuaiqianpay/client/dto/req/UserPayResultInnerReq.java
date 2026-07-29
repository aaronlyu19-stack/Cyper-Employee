package cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req;

import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.base.KqXmlContent;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants.KqBizType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

/**
 * @author liMingLiang
 * @date 2019-05-17
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlType
@XmlRootElement(name = "QryTxnMsgContent")
@XmlAccessorType(XmlAccessType.FIELD)
public class UserPayResultInnerReq extends KqXmlContent {

    @XmlElement(name = "externalRefNumber", required = true)
    private String bizSerial;

    @XmlElement(name = "txnType", required = true)
    private String txnType = "PUR";

    @XmlElement(name = "merchantId", required = true)
    private String merchantId;

    @Override
    public KqBizType obtainKqBizType() {
        return KqBizType.USER_PAY_RESULT;
    }
}
