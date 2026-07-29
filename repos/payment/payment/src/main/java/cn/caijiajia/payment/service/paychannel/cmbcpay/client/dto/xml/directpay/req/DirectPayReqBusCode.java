package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlType
@XmlRootElement(name = "SDKPAYRQX")
@XmlAccessorType(XmlAccessType.FIELD)
public class DirectPayReqBusCode {
    /**
     * 业务类别
     */
    @XmlElement(name = "BUSCOD", required = true)
    private String busCod = "N02031";
}
