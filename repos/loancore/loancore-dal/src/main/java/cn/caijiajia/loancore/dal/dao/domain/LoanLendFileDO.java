package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 账务借款文件DO
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LoanLendFileDO extends BaseDO{
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 放款流水号
     */
    private String exBizOrderId;
    /**
     * 外部平台订单号
     */
    private String outOrderNo;
    /**
     * 资方订单号
     */
    private String fundOrderNo;
    /**
     * 借款时间
     */
    private Date lendDate;
    /**
     * 放款成功时间
     */
    private Date withdrawDate;
    /**
     * 贷款本金
     */
    private Integer loanPrincipal;
    /**
     * 总期数
     */
    private Integer loanTerm;
    /**
     * 贷款用途
     */
    private String lendPurpose;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 客户风险定价
     */
    private BigDecimal riskIntRate;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 资产
     */
    private String assetId;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 执行状态：INIT（初始化）、PROCESSING（处理中）、SUCCESS（同步成功）、FAILED（同步失败）
     */
    private String handleStatus;
    /**
     * 异常信息
     */
    private String errorMsg;
}
