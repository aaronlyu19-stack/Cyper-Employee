package cn.caijiajia.payment.bo.allinpay;

import lombok.Data;
import lombok.ToString;

import javax.xml.bind.annotation.*;

/**
 * 用户代扣分账BO
 *
 * Created by Panyuanyuan on 17/9/11.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement(name = "LEDGERDTL")
@Data
@ToString
public class AllinPayUserPayLedgerdtlBo {

    /** 记录序号 */
    @XmlElement(name = "SN")
    private String sequenceNo;

    /** 分账商户代码 */
    @XmlElement(name = "MERCHANT_ID")
    private String merchantId;

    /** 分账金额 */
    @XmlElement(name = "AMOUNT")
    private Integer amount;
}
