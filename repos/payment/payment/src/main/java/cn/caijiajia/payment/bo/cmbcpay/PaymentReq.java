package cn.caijiajia.payment.bo.cmbcpay;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@XStreamAlias("CMBSDKPGK")
public class PaymentReq {
    @XStreamAlias("INFO")
    private InfoBo infoBo;

    @XStreamAlias("NTOPRMODX")
    private BusModBo busModBo;

    @XStreamAlias("NTIBCOPRX")
    private PaymentInfoBo paymentInfoBo;
}
