package cn.caijiajia.payment.bo.allinpay;

import lombok.Data;
import lombok.ToString;

import javax.xml.bind.annotation.*;

/**
 * 用户代扣 TRANS BO
 *
 * Created by Panyuanyuan on 17/9/9.
     */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement(name = "TRANS")
@Data
@ToString
public class AllinPayUserPayTransBo {

    /** 业务代码 */
    @XmlElement(name = "BUSINESS_CODE", required = true)
    private String businessCode;

    /** 商户代码 */
    @XmlElement(name = "MERCHANT_ID", required = true)
    private String merchantId;

    /** 提交时间 */
    @XmlElement(name = "SUBMIT_TIME", required = true)
    private String submitTime;

    /** 银行代码 */
    @XmlElement(name = "BANK_CODE", required = true)
    private String bankCode;

    /** 银行账号 */
    @XmlElement(name = "ACCOUNT_NO", required = true)
    private String accountNo;

    /** 持卡人姓名 */
    @XmlElement(name = "ACCOUNT_NAME", required = true)
    private String accountName;

    /** 账号属性 */
    @XmlElement(name = "ACCOUNT_PROP", required = true)
    private String accountProp;

    /** 金额,单位为分 */
    @XmlElement(name = "AMOUNT", required = true)
    private Integer amount;

    /** 手机号 */
    @XmlElement(name = "TEL", required = true)
    private String tel;

    /** 证件号码 */
    @XmlElement(name = "ID", required = true)
    private String id;

    /** 证件类型 */
    @XmlElement(name = "ID_TYPE", required = true)
    private String idType = "0";

}
