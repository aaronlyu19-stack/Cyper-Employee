package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlType
@XmlRootElement(name = "NTSTLLSTZ")
@XmlAccessorType(XmlAccessType.FIELD)
public class DirectPayResultRespPayload {

    /**
     * 流程实例号
     */
    @XmlElement(name = "REQNBR", required = true)
    private String reqNbr;

    /**
     * 业务编码
     */
    @XmlElement(name = "BUSCOD", required = true)
    private String busCode;

    /**
     * 业务模式
     */
    @XmlElement(name = "BUSMOD", required = true)
    private String busMode;

    /**
     * 对方参考号
     */
    @XmlElement(name = "YURREF", required = true)
    private String yurRef;

    /**
     * 业务请求状态
     */
    @XmlElement(name = "REQSTS", required = true)
    private String reqSts;

    /**
     * 业务处理结果
     */
    @XmlElement(name = "RTNFLG", required = true)
    private String rtnFlg;
}
