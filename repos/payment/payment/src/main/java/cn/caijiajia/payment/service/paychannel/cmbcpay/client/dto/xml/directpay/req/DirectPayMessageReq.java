package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.req;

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
public class DirectPayMessageReq {

    @XmlElement(name = "INFO", required = true)
    private DirectPayReqInfo info;

    @XmlElement(name = "SDKPAYRQX", required = true)
    private DirectPayReqBusCode busMod;

    @XmlElement(name = "DCOPDPAYX", required = true)
    private DirectPayReqPayload payload;
}
