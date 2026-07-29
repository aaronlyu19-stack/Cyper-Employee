package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlType
@XmlRootElement(name = "NTQRYSTYX1")
@XmlAccessorType(XmlAccessType.FIELD)
public class DirectPayResultReqBusCode {

    /**
     * 业务类别
     */
    @XmlElement(name = "BUSCOD", required = true)
    private String busCod = "N02031";

    /**
     * 业务参考号,只查询指定的业务参考号交易
     */
    @XmlElement(name = "YURREF", required = true)
    private String yurRef;

    /**
     * 起始日期
     * 按经办日期查询，起始结束日期间隔不能超过一周 起始日期不可小于当前日期前90天（日切零点附近的交易若查询不到可尝试跨日查询）
     */
    @XmlElement(name = "BGNDAT", required = true)
    private String beginDate;

    /**
     * 结束日期
     */
    @XmlElement(name = "ENDDAT", required = true)
    private String endDate;
}
