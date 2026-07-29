package cn.caijiajia.payment.bo.allinpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement(name = "ACQUERYREQ")
public class AccountInfoQueryReqBo {

    /**
     * 账户号
     */
    @XmlElement(name = "ACCTNO", required = true)
    private String accountNo;
}
