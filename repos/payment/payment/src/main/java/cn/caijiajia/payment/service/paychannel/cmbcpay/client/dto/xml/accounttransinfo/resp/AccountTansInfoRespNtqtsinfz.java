package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.accounttransinfo.resp;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlType
@XmlRootElement(name = "NTQTSINFZ")
@XmlAccessorType(XmlAccessType.FIELD)
public class AccountTansInfoRespNtqtsinfz {

    /**
     * 交易日
     */
    @XmlElement(name = "ETYDAT", required = true)
    private String etyDat;

    /**
     * 交易时间
     */
    @XmlElement(name = "ETYTIM", required = true)
    private String etyTim;

    /**
     * 开始计息的日期
     */
    @XmlElement(name = "VLTDAT")
    private String vltDat;

    /**
     * 交易类型
     */
    @XmlElement(name = "TRSCOD")
    private String trsCod;

    /**
     * 摘要
     */
    @XmlElement(name = "NARYUR")
    private String naryur;

    /**
     * 借方金额
     */
    @XmlElement(name = "TRSAMTD")
    private String trsAmtd;

    /**
     * 贷方金额
     */
    @XmlElement(name = "TRSAMTC")
    private String trsAmtc;

    /**
     * 借贷标记, C:贷；D:借
     */
    @XmlElement(name = "AMTCDR")
    private String amtCdr;

    /**
     * 余额
     */
    @XmlElement(name = "TRSBLV")
    private String trsBlv;

    /**
     * 流水号
     */
    @XmlElement(name = "REFNBR")
    private String refNbr;

    /**
     * 流水号
     */
    @XmlElement(name = "REQNBR")
    private String reqNbr;

    /**
     * 业务名称
     */
    @XmlElement(name = "BUSNAM")
    private String busNam;

    /**
     * 用途
     */
    @XmlElement(name = "NUSAGE")
    private String nusAge;

    /**
     * 业务参考号
     */
    @XmlElement(name = "YURREF")
    private String yurRef;

    /**
     * 业务摘要
     */
    @XmlElement(name = "BUSNAR")
    private String busNar;

    /**
     * 业务摘要
     */
    @XmlElement(name = "OTRNAR")
    private String otrNar;

    /**
     * 收/付方开户地区
     */
    @XmlElement(name = "C_RPYBBK")
    private String crpyBbk;

    /**
     * 收/付方名称
     */
    @XmlElement(name = "RPYNAM")
    private String rpyNam;

    /**
     * 收/付方帐号
     */
    @XmlElement(name = "RPYACC")
    private String rpyAcc;

    /**
     * 收/付方开户行行号
     */
    @XmlElement(name = "RPYBBN")
    private String rpyBbn;

    /**
     * 收/付方开户行名
     */
    @XmlElement(name = "RPYBNK")
    private String rpyBnk;

    /**
     * 收/付方开户行地址
     */
    @XmlElement(name = "RPYADR")
    private String rpyAdr;

    /**
     * 母/子公司所在地区
     */
    @XmlElement(name = "C_GSBBBK")
    private String cgsbBbk;

    /**
     * 母/子公司帐号
     */
    @XmlElement(name = "GSBACC")
    private String gsbAcc;

    /**
     * 母/子公司名称
     */
    @XmlElement(name = "GSBNAM")
    private String gsbNam;

    /**
     * 信息标志
     */
    @XmlElement(name = "INFFLG")
    private String infFlg;

    /**
     * 有否附件信息标志
     */
    @XmlElement(name = "ATHFLG")
    private String athFlg;

    /**
     * 票据号
     */
    @XmlElement(name = "CHKNBR")
    private String chkNbr;

    /**
     * 冲帐标志
     */
    @XmlElement(name = "RSVFLG")
    private String rsvFlg;

    /**
     * 扩展摘要
     */
    @XmlElement(name = "NAREXT")
    private String narExt;

    /**
     * 交易分析码
     */
    @XmlElement(name = "TRSANL")
    private String trsanl;

    /**
     * 商务支付订单号
     */
    @XmlElement(name = "REFSUB")
    private String refSub;

    /**
     * 企业识别码
     */
    @XmlElement(name = "FRMCOD")
    private String frmCod;

}
