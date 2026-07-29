package cn.caijiajia.payment.bo.cmbcpay;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@XStreamAlias("NTIBCOPRX")
public class PaymentInfoBo {
    /*
     * 流水号
     */
    @XStreamAlias("SQRNBR")
    private String serialNo;
    /*
     * 付款账号银行号
     */
    @XStreamAlias("BBKNBR")
    private String bankNo;
    /*
     * 付款账号
     */
    @XStreamAlias("ACCNBR")
    private String payAccountNo;
    /*
     * 协议号
     */
    @XStreamAlias("CNVNBR")
    private String protocolNo;
    /*
     * 业务参考号
     */
    @XStreamAlias("YURREF")
    private String businessNum;
    /*
     * 币种
     */
    @XStreamAlias("CCYNBR")
    private String currencyType;
    /*
     * 金额
     */
    @XStreamAlias("TRSAMT")
    private BigDecimal amount;
    /*
     * 收方编号
     */
    @XStreamAlias("CRTSQN")
    private String crtsqn;
    /*
     * 通知方式一
     */
    @XStreamAlias("NTFCH1")
    private String notice1;
    /*
     * 通知方式二
     */
    @XStreamAlias("NTFCH2")
    private String notice2;
    /*
     * 收款人户名
     */
    @XStreamAlias("CDTNAM")
    private String accountName;
    /*
     * 收款人账号
     */
    @XStreamAlias("CDTEAC")
    private String accountNo;
    /*
     * 收款行行号
     */
    @XStreamAlias("CDTBRD")
    private String dueBankNo;
    /*
     * 业务类型编码
     */
    @XStreamAlias("TRSTYP")
    private String busType;
    /*
     * 业务种类编码
     */
    @XStreamAlias("TRSCAT")
    private String busClass;
    /*
     * 附言
     */
    @XStreamAlias("RMKTXT")
    private String remarkTxt;
    /*
     * 保留字 30
     */
    @XStreamAlias("RSV30Z")
    private String RSV30Z;
}
