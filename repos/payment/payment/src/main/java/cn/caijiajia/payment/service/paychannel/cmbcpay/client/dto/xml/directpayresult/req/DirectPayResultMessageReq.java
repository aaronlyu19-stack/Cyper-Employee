package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@XmlType
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "CMBSDKPGK")
public class DirectPayResultMessageReq {

    @XmlElement(name = "INFO", required = true)
    private DirectPayResultReqInfo info;

    @XmlElement(name = "NTQRYSTYX1", required = true)
    private DirectPayResultReqBusCode busMod;
}
