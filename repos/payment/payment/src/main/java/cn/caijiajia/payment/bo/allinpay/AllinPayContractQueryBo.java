package cn.caijiajia.payment.bo.allinpay;

import lombok.*;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType
@XmlRootElement(name = "QAGRINFO")
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AllinPayContractQueryBo {

    //商户代码
    @XmlElement(name = "MERCHANT_ID")
    private String merchantId;

    //协议类型
    @XmlElement(name = "AGRTYPE")
    private String agrType;

    //查询模式
    @XmlElement(name = "QUERY_MODE")
    private String queryMode;

    //账号(卡号)
    @XmlElement(name = "ACCOUNT_NO")
    private String accountNo;
}
