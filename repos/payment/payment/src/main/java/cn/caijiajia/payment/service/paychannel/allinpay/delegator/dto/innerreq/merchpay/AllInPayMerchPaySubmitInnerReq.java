package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.innerreq.merchpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

/**
 * @author liMingLiang
 * @date 2019-12-23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement(name = "TRANS")
public class AllInPayMerchPaySubmitInnerReq {

    /**
     * 业务代码
     */
    @Builder.Default
    @XmlElement(name = "BUSINESS_CODE", required = true)
    private String businessCode = "09900";

    /**
     * 商户代码
     */
    @XmlElement(name = "MERCHANT_ID", required = true)
    private String merchantId;

    /**
     * 提交时间
     */
    @XmlElement(name = "SUBMIT_TIME", required = true)
    private String submitTime;

    /**
     * 银行代码
     */
    @XmlElement(name = "BANK_CODE", required = false)
    private String bankCode;

    /**
     * 账号类型
     * <p>
     * 00银行卡，01存折，02信用卡。不填默认为银行卡00。
     */
    @XmlElement(name = "ACCOUNT_TYPE", required = true)
    private String accountType;

    /**
     * 账号
     */
    @XmlElement(name = "ACCOUNT_NO", required = true)
    private String accountNo;

    /**
     * 账号名
     */
    @XmlElement(name = "ACCOUNT_NAME", required = true)
    private String accountName;

    /**
     * 账号属性，0私人，1公司。不填时，默认为私人0。
     */
    @Builder.Default
    @XmlElement(name = "ACCOUNT_PROP", required = true)
    private String accountProp = "0";

    /**
     * 金额
     * 整数，单位分
     */
    @XmlElement(name = "AMOUNT", required = true)
    private Long amount;

    /**
     * 货币类型
     * <p>
     * 人民币：CNY, 港元：HKD，美元：USD。不填时，默认为人民币。
     */
    @Builder.Default
    @XmlElement(name = "CURRENCY", required = true)
    private String currency = "CNY";

    /**
     * 开户证件类型
     */
    @Builder.Default
    @XmlElement(name = "ID_TYPE", required = true)
    private String idType = "0";

    /**
     * 证件号
     */
    @XmlElement(name = "ID", required = false)
    private String id;

}
