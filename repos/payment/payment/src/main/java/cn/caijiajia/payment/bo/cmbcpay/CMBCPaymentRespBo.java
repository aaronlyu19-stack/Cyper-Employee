package cn.caijiajia.payment.bo.cmbcpay;


import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@XStreamAlias("CMBSDKPGK")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CMBCPaymentRespBo {
    @XStreamAlias("INFO")
    public CMBCRespInfoBo respInfoBo;

    @XStreamAlias("NTOPRRTNZ")
    public CMBCPaymentRespBodyBo cmbcPaymentRespBodyBo;

    @XStreamAlias("NTOPRDRTZ")
    public CMBCPaymentRespRSVBo CMBCPaymentRespRSVBo;
}
