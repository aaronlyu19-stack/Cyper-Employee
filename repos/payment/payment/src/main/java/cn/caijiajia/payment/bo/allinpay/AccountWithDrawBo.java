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
@XmlRootElement(name = "CASHREQ")
public class AccountWithDrawBo {
    /**
     * 通联账户，必须允许提现
     */
    @XmlElement(name = "ACCTNO", required = true)
    private String accountNo;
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
