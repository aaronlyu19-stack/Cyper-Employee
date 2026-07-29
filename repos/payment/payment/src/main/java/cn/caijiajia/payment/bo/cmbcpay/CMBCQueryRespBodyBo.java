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
@XStreamAlias("NTWAUEBPZ")
public class CMBCQueryRespBodyBo {

    /**
     * 流程实例号
     */
    @XStreamAlias("REQNBR")
    private String processNo;

    /*
     * 业务类型 N31010:跨行付款 N31011:跨行收款
     */
    @XStreamAlias("BUSCOD")
    private String busCod;

    /*
     * 业务模式
     */
    @XStreamAlias("BUSMOD")
    private String busMod;

    /**
     * 银行号
     */
    @XStreamAlias("BBKNBR")
    private String bankNo;

    /**
     * 付款账号
     */
    @XStreamAlias("ACCNBR")
    private String payAccountNo;

    /*
     * 币种
     */
    @XStreamAlias("CCYNBR")
    private String currencyType;

    /**
     * 交易金额
     */
    @XStreamAlias("TRSAMT")
    private BigDecimal amount;

    /**
     * 经办日期
     */
    @XStreamAlias("OPRDAT")
    private String operationDate;

    /*
     * 业务参考号
     */
    @XStreamAlias("YURREF")
    private String businessNum;

    /**
     * 请求状态
     */
    @XStreamAlias("REQSTS")
    private String reqStatus;

    /**
     * 业务处理结果
     */
    @XStreamAlias("RTNFLG")
    private String returnFlag;

    /**
     * 附件标志
     */
    @XStreamAlias("ATHFLG")
    private String attachmentFlag;

    /**
     * 保留字
     */
    @XStreamAlias("RSV50Z")
    private String rsv;
}
