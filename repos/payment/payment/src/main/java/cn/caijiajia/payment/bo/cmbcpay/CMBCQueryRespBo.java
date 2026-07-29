package cn.caijiajia.payment.bo.cmbcpay;


import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@XStreamAlias("CMBSDKPGK")
@AllArgsConstructor
@NoArgsConstructor
public class CMBCQueryRespBo {

    @XStreamAlias("INFO")
    public CMBCRespInfoBo respInfoBo;

    @XStreamAlias("NTWAUEBPZ")
    public CMBCQueryRespBodyBo cmbcQueryRespBodyBo;
}
