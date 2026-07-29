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
 * @date 2019-05-15
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlType
@XmlRootElement(name = "indAuthContent")
@XmlAccessorType(XmlAccessType.FIELD)
public class ContractSignInnerReq extends KqXmlContent {

    @XmlElement(name = "merchantId", required = true)
    private String merchantId;

    @XmlElement(name = "terminalId", required = true)
    private String terminalId;

    /**
     * 压缩uid到32位
     */
    @XmlElement(name = "customerId", required = true)
    private String customerId;

    @XmlElement(name = "externalRefNumber", required = true)
    private String bizSerial;

    @XmlElement(name = "pan", required = true)
    private String cardNo;

    @XmlElement(name = "cardHolderName", required = true)
    private String userName;

    @XmlElement(name = "idType", required = true)
    private String idType = "0";

    @XmlElement(name = "cardHolderId", required = true)
    private String idNo;

    @XmlElement(name = "phoneNO", required = true)
    private String mobile;

    @Override
    public KqBizType obtainKqBizType() {
        return KqBizType.CONTRACT_SIGN;
    }
}
