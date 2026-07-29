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
@XStreamAlias("NTOPRMODX")
public class BusModBo {
    /*
     * 业务模式
     */
    @XStreamAlias("BUSMOD")
    private String busMod;
}
