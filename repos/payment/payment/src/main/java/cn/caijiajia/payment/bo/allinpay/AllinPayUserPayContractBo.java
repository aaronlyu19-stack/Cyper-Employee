package cn.caijiajia.payment.bo.allinpay;

import lombok.*;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement(name = "FASTTRX")
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AllinPayUserPayContractBo {


    //商户代码
    @XmlElement(name = "BUSINESS_CODE")
    private String businessCode;

    //商户ID
    @XmlElement(name = "MERCHANT_ID")
    private String merchantId;

    //提交时间YYYYMMDDHHMMSS
    @XmlElement(name = "SUBMIT_TIME")
    private String submitTime;

    //协议号
    @XmlElement(name = "AGRMNO")
    private String agrmno;

    //账号
    @XmlElement(name = "ACCOUNT_NO")
    private String accountNo;

    //账号名
    @XmlElement(name = "ACCOUNT_NAME")
    private String accountName;

    //金额 单位分
    @XmlElement(name = "AMOUNT")
    private Integer amount;

    //货币类型
    @XmlElement(name = "CURRENCY")
    private String currency;

    //开户证件类型
    @XmlElement(name = "ID_TYPE")
    private String idType;

    //证件号
    @XmlElement(name = "ID")
    private String id;

    //手机号
    @XmlElement(name = "TEL")
    private String tel;

    //有效期
    @XmlElement(name = "VAILDDATE")
    private String vaildDate;

    //自定义用户号
    @XmlElement(name = "CUST_USERID")
    private String custUserId;

    //交易附言
    @XmlElement(name = "SUMMARY")
    private String summary;

    //备注
    @XmlElement(name = "REMARK")
    private String remark;
}
