package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.resp;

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
public class DirectPayMessageResp {

    @XmlElement(name = "INFO", required = true)
    private DirectPayRespInfo info;

    @XmlElement(name = "NTQPAYRQZ", required = true)
    private DirectPayRespPayload payload;
}
