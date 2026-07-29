package cn.caijiajia.payment.bo.cmbcpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TradeQueryResp {
    /*
     * 流程实例号
     */
    private String REQNBR;
    /*
     * NP交易流水号
     */
    private String TRXNBR;
    /*
     * 交易方向 I：提回 O：提出
     */
    private String TRXDIR;
    /*
     * 报文类型 101：网银贷记 103：网银借记 105：第三方贷记
     */
    private String MSGNBR;
    /*
     * 交易日期
     */
    private String TRXDAT;
    /*
     * 交易状态
     */
    private String TRXSTS;
    /*
     * 报文键值
     */
    private String IBPKEY;
    /*
     * 委托日期
     */
    private String TRSDAT;
    /*
     * 委托时间
     */
    private String TRSTIM;
    /*
     * 内部协议号
     */
    private String CNVNBR	;
    /*
     * 我行客户户口
     */
    private String CLTEAC;
    /*
     * 我行客户号
     */
    private String CLTNBR;
    /*
     * 付款人开户行行号
     */
    private String ACRBRD;

}
