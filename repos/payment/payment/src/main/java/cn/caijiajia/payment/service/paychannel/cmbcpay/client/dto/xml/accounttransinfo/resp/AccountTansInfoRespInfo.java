package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.accounttransinfo.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlType
@XmlRootElement(name = "INFO")
@XmlAccessorType(XmlAccessType.FIELD)
public class AccountTansInfoRespInfo {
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
