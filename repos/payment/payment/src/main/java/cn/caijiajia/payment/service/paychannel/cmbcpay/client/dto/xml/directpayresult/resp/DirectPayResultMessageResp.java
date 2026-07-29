package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.resp;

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
public class DirectPayResultMessageResp {

    @XmlElement(name = "INFO", required = true)
    private DirectPayResultRespInfo info;

    @XmlElement(name = "NTSTLLSTZ", required = true)
    private DirectPayResultRespPayload payload;
}
