package cn.caijiajia.payment.bo.allinpay;

import lombok.Data;
import lombok.ToString;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

/**
 * 用户代扣分账BO
 *
 * Created by Panyuanyuan on 17/9/9.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement(name = "LEDGERS")
@Data
@ToString
public class AllinPayUserPayLedgersBo {

    /** 分账对象 */
    @XmlElement(name = "LEDGERDTL")
    private List<AllinPayUserPayLedgerdtlBo> ledgerdtlBos;
}
