package cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.base;

import lombok.Data;

import javax.xml.bind.annotation.*;

/**
 * @author liMingLiang
 * @date 2019-05-15
 */
@Data
@XmlType
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "MasMessage")
public class MasMessage {

    @XmlElementRef
    private KqXmlContent content;

    @XmlElement(name = "version", required = true)
    private String version = "1.0";

    @XmlAttribute(name = "xmlns", required = true)
    private String xmlns = "http://www.99bill.com/mas_cnp_merchant_interface";
}
