package cn.caijiajia.payment.bo.cmbcpay;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@XStreamAlias("NTOPRDRTZ")
public class CMBCPaymentRespRSVBo {

    /**
     * 等待时间
     */
    @XStreamAlias("RTNTIM")
    private String waitingTime;

    /**
     * 保留字
     */
    @XStreamAlias("RSV50Z")
    private String rsv;
}
