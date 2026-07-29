package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlType
@XmlRootElement(name = "INFO")
@XmlAccessorType(XmlAccessType.FIELD)
public class DirectPayResultRespInfo {
    /**
     * 函数名
     */
    @XmlElement(name = "FUNNAM", required = true)
    private String funName;

    /**
     * 数据格式 2：xml格式三
     */
    @XmlElement(name = "DATTYP", required = true)
    private int dateType;

    /**
     * 返回代码
     */
    @XmlElement(name = "RETCOD", required = true)
    private String retCode;

    /**
     * 错误信息
     */
    @XmlElement(name = "ERRMSG", required = true)
    private String retMsg;
}
