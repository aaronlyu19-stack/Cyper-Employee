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
@XStreamAlias("INFO")
public class InfoBo {
    /*
     * 函数名
     */
    @XStreamAlias("FUNNAM")
    private String funName;
    /*
     * 数据格式 2：xml格式三
     */
    @XStreamAlias("DATTYP")
    private int dateType;
    /*
     * 登陆用户名
     */
    @XStreamAlias("LGNNAM")
    private String lgnName;
}
