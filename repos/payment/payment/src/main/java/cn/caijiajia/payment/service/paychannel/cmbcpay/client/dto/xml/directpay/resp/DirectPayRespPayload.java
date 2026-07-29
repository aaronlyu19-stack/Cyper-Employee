package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlType
@XmlRootElement(name = "NTQPAYRQZ")
@XmlAccessorType(XmlAccessType.FIELD)
public class DirectPayRespPayload {

    /**
     * 流水号
     */
    @XmlElement(name = "SQRNBR", required = true)
    private String sqrNbr;

    /**
     * 业务参考号
     */
    @XmlElement(name = "YURREF", required = true)
    private String yurRef;

    /**
     * 流程实例号
     */
    @XmlElement(name = "REQNBR", required = true)
    private String reqNbr;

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

    /**
     * 待处理操作序列
     */
    @XmlElement(name = "OPRSQN", required = true)
    private String oprSqn;

    /**
     * 操作别名
     */
    @XmlElement(name = "OPRALS", required = true)
    private String oprAls;

    /**
     * 错误码
     */
    @XmlElement(name = "ERRCOD", required = true)
    private String errCode;

    /**
     * 错误文本
     */
    @XmlElement(name = "ERRTXT", required = true)
    private String errTxt;
}
