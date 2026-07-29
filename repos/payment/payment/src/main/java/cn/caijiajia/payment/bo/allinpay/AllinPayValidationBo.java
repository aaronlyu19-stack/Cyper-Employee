package cn.caijiajia.payment.bo.allinpay;

import lombok.Data;
import lombok.ToString;

import javax.xml.bind.annotation.*;

/**
 * Created by LiLinZhi
 * Date: 17/9/8
 * Time: 上午11:28
 * Version: 1.0
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement(name = "VALIDR")
@Data
@ToString
public class AllinPayValidationBo {

    @XmlElement(name = "MERCHANT_ID", required = true)
    private String merchantId;  //商户代码:商户ID

    @XmlElement(name = "SUBMIT_TIME", required = true)
    private String submitTime;  //提交时间:YYYYMMDDHHMMSS

    @XmlElement(name = "BANK_CODE", required = true)
    private String bankCode;    //银行代码

    @XmlElement(name = "ACCOUNT_TYPE", required = true)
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

    @XmlElement(name = "TEL")
    private String tel;         //手机号

}
