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
public class QueryResultInfoBo {
    /*
     * 业务类型 N31010:跨行付款 N31011:跨行收款
     */
    @XStreamAlias("BUSCOD")
    private String busCod;
    /*
     * 业务参考号
     */
    @XStreamAlias("YURREF")
    private String businessNum;
    /*
     * 起始日期
     */
    @XStreamAlias("BGNDAT")
    private String beginData;
    /*
     * 结束日期
     */
    @XStreamAlias("ENDDAT")
    private String endData;
    /*
     * 保留字50
     */
    @XStreamAlias("RSV50Z")
    private String rsv50z;
}
