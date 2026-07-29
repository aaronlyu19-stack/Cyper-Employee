package cn.caijiajia.payment.bo.allinpay;

import lombok.*;

import javax.xml.bind.annotation.*;

/**
 * @author LiLinZhi
 * @date 2018-06-19 上午11:11
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement(name = "FAGRA")
@Data
@ToString
public class ContractSignSmsBo {

    @XmlElement(name = "MERCHANT_ID", required = true)
    private String merchantId;  //商户代码:商户ID

    @XmlElement(name = "BANK_CODE")
    private String bankCode;    //银行代码

    @XmlElement(name = "ACCOUNT_TYPE")
    private String accountType; //账号类型:00银行卡，01存折，02信用卡。不填默认为银行卡00

    @XmlElement(name = "ACCOUNT_NO", required = true)
    private String accountNo;   //账号:银行卡或存折号码

    @XmlElement(name = "ACCOUNT_NAME", required = true)
    private String accountName; //账号名:银行卡或存折上的所有人姓名

    @XmlElement(name = "ACCOUNT_PROP", required = true)
    private String accountProp; //账号属性:0私人，1公司。不填时，默认为私人0

    @XmlElement(name = "ID_TYPE", required = true)
    private String idType;      //开户证件类型:0：身份证,1: 户口簿，2：护照

    @XmlElement(name = "ID", required = true)
    private String id;          //证件号

    @XmlElement(name = "TEL", required = true)
    private String tel;         //手机号

    @XmlElement(name = "REMARK")
    private String remark;
}