package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Title: 对资借据日志表
 * Description: 对资借据日志表
 * Copyright: 数禾科技 Copyright(c) 2025-03-16
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_loan_fund_log")
public class ClsLoanFundLogPo  extends BasePo{

    /**
     * 客户uid
     */
    private String uid;
    /**
     * 借据编号
     */
    private String billNo;
    /**
     * 借据变动序列号
     */
    private String eventId;
    /**
     * 关联编号
     */
    private String logUnionId;
    /**
     * 外部业务流水号
     */
    private String adjustId;
    /**
     * 借据调整类型
     */
    private String adjustType;
    /**
     * 流水推送状态
     */
    private String adjustStatus;
    /**
     * 原始借据状态
     */
    private String preLoanStatus;
    /**
     * 当前借据状态
     */
    private String postLoanStatus;
    /**
     * 资方
     */
    private String bank;
    /**
     * 资金包
     */
    private String assetId;
    /**
     * 借据还款金额
     */
    private Integer repayAmount;
    /**
     * 还款渠道
     */
    private String channel;
    /**
     * 还款扣款入账流水号
     */
    private String inComeserial;
    /**
     * 交易时间
     */
    private Date transDate;
    /**
     * 扩展字段
     */
    private String extInfo;
    /**
     * 变更分期
     */
    private String adjustTerm;
    /**
     * 结清类型
     */
    private String paidOutType;
    /**
     * 总期数
     */
    private Integer loanTerm;
    /**
     * 对客定价
     */
    private BigDecimal intRate;
    /**
     * 资金方成本利率(保费切线)
     */
    private BigDecimal fundCostIntRate;
    /**
     * 真实资金方成本利率
     */
    private BigDecimal realFundCostIntRate;
    /**
     * 借据本金
     */
    private Integer loanPrin;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 放款日期（起息日）
     */
    private Date withdrawDate;

    /**
     * 原业务流水号
     */
    private String oriBizSerial;
}
