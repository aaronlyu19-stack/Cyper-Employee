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
@XmlRootElement(name = "TRANSFER")
public class AllInPayCreditCardRepaySubmitInnerReq {

    /**
     * 业务代码
     */
    @XmlElement(name = "BUSINESS_CODE", required = true)
    private String businessCode;

    /**
     * 商户代码
     */
    @XmlElement(name = "MERCHANT_ID", required = true)
    private String merchantId;

    /**
     * 提交时间
     * <p>
     * YYYYMMDDHHMMSS
     */
    @XmlElement(name = "SUBMIT_TIME", required = true)
    private String submitTime;

    /**
     * 账号名
     */
    @XmlElement(name = "ACCOUNT_NAME", required = true)
    private String accountName;

    /**
     * 扣款借记卡银行账号
     */
    @XmlElement(name = "FROM_ACCOUNT_NO", required = true)
    private String fromAccountNo;

    /**
     * 银行代码
     */
    @XmlElement(name = "FROM_BANK_CODE", required = false)
    private String fromBankCode;

    /**
     * 还款信用卡银行账号
     */
    @XmlElement(name = "TO_ACCOUNT_NO", required = true)
    private String toAccountNo;

    /**
     * 银行代码
     */
    @XmlElement(name = "TO_BANK_CODE", required = false)
    private String toBankCode;

    /**
     * 储蓄卡扣款金额,单位为分
     */
    @XmlElement(name = "FROM_AMOUNT", required = true)
    private Integer deductAmount;

    /**
     * 信用卡还款金额,单位为分
     */
    @XmlElement(name = "AMOUNT", required = true)
    private Integer repayAmount;

    /**
     * 证件类型
     */
    @Builder.Default
    @XmlElement(name = "ID_TYPE", required = true)
    private String idType = "0";

    /**
     * 证件号码
     */
    @XmlElement(name = "ID", required = true)
    private String idNo;

}
