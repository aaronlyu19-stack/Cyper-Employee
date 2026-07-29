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
public class QueryResultReq {
    @XStreamAlias("INFO")
    private InfoBo infoBo;

    @XStreamAlias("NTQRYEBYX1")
    private QueryResultInfoBo ntqryebyx;
}
