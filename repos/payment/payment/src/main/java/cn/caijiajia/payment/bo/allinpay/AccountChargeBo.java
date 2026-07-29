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
@XmlRootElement(name = "CHARGEREQ")
public class AccountChargeBo {

    /**
     * 业务代码
     */
    @XmlElement(name = "BUSINESS_CODE", required = true)
    private String businessCode;
    /**
     * 银行帐户
     */
    @XmlElement(name = "BANKACCT", required = true)
    private String bankAccountNo;
    /**
     * 金额
     */
    @XmlElement(name = "AMOUNT", required = true)
    private Long amount;
}
