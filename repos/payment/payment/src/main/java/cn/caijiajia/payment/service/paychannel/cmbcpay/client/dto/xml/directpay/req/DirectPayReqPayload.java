package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.req;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlType
@XmlRootElement(name = "DCOPDPAYX")
@XmlAccessorType(XmlAccessType.FIELD)
public class DirectPayReqPayload {

    /**
     * 业务参考号
     */
    @XmlElement(name = "YURREF", required = true)
    private String yurRef;

    /**
     * 付方帐号
     */
    @XmlElement(name = "DBTACC", required = true)
    private String dbtAccount;

    /**
     * 付方开户地区代码
     */
    @XmlElement(name = "DBTBBK", required = true)
    private String dbtBbk;

    /**
     * 交易金额
     */
    @XmlElement(name = "TRSAMT", required = true)
    private String transAmount;

    /**
     * 币种代码
     */
    @XmlElement(name = "CCYNBR", required = true)
    private String ccyNbr = "10";

    /**
     * 结算方式代码
     */
    @XmlElement(name = "STLCHN", required = true)
    private String stlChn = "N";

    /**
     * 用途，对应对账单中的摘要 NARTXT
     */
    @XmlElement(name = "NUSAGE", required = true)
    private String nusAge;

    /**
     * 业务摘要，用于企业付款时 填写说明或者备注。
     */
    @XmlElement(name = "BUSNAR", required = true)
    private String busNar;

    /**
     * 收方帐号
     */
    @XmlElement(name = "CRTACC", required = true)
    private String crtAccount;

    /**
     * 收方帐户名
     */
    @XmlElement(name = "CRTNAM", required = true)
    private String crtAccountName;

    /**
     * 收方行号
     */
    @XmlElement(name = "BRDNBR", required = true)
    private String brdNbr;

    /**
     * 收方开户行
     */
    @XmlElement(name = "CRTBNK", required = true)
    private String crtBankName;

    /**
     * 收方行地址
     */
    @XmlElement(name = "CRTADR", required = true)
    private String crtBankAddress;

    /**
     * 系统内外标志
     */
    @XmlElement(name = "BNKFLG", required = true)
    private String bnkFlg = "N";
}
