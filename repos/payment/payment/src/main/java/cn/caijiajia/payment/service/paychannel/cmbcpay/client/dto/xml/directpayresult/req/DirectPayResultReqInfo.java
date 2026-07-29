package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.req;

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
public class DirectPayResultReqInfo {
    /**
     * 函数名
     */
    @XmlElement(name = "FUNNAM", required = true)
    private String funName = "NTQRYSTY";
    /**
     * 数据格式 2：xml格式三
     */
    @XmlElement(name = "DATTYP", required = true)
    private int dateType = 2;
    /**
     * 登陆用户名
     */
    @XmlElement(name = "LGNNAM", required = true)
    private String lgnName;
}
