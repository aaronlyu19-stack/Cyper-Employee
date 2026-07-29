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
@XmlRootElement(name = "indAuthDynVerifyContent")
@XmlAccessorType(XmlAccessType.FIELD)
public class ContractVerifyInnerReq extends KqXmlContent {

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

    @XmlElement(name = "validCode", required = true)
    private String vCode;

    @XmlElement(name = "token", nillable = true)
    private String token;

    @XmlElement(name = "phoneNO", nillable = true)
    private String mobile;


    @Override
    public KqBizType obtainKqBizType() {
        return KqBizType.CONTRACT_VERIFY;
    }
}
