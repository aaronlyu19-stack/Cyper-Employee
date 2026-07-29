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
@XmlRootElement(name = "FAGRC")
@Data
@ToString
public class ContractSignBo {

    @XmlElement(name = "MERCHANT_ID", required = true)
    private String merchantId;  //商户代码:商户ID

    @XmlElement(name = "SRCREQSN")
    private String srcReqSn;   //预签约请求流水号

    @XmlElement(name = "VERCODE")
    private String verCode;    //验证码

    @XmlElement(name = "ACCOUNT_NO", required = true)
    private String accountNo;   //账号:银行卡或存折号码

    @XmlElement(name = "ACCOUNT_NAME", required = true)
    private String accountName; //账号名:银行卡或存折上的所有人姓名

    @XmlElement(name = "ID_TYPE", required = true)
    private String idType;      //开户证件类型:0：身份证,1: 户口簿，2：护照

    @XmlElement(name = "ID")
    private String id;          //证件号

    @XmlElement(name = "TEL")
    private String tel;         //手机号
}