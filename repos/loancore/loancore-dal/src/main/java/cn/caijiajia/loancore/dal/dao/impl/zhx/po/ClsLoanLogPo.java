package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Title: 对客借据日志表
 * Description: 对客借据日志表
 * Copyright: 数禾科技 Copyright(c) 2025-03-16
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_loan_log")
public class ClsLoanLogPo extends BasePo {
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
     * 原始借据逾期状态
     */
    private String preOverdueStatus;
    /**
     * 当前借据逾期状态
     */
    private String postOverdueStatus;
    /**
     * 原始借据日切逾期状态
     */
    private String preCutdayExceedStatus;
    /**
     * 当前借据日切逾期状态
     */
    private String postCutdayExceedStatus;
    /**
     * 资方
     */
    private String bank;
    /**
     * 资金包
     */
    private String assetId;
    /**
     * 还款渠道
     */
    private String channel;
    /**
     * 借据还款金额
     */
    private Integer repayAmount;
    /**
     * 还款扣款入账流水号
     */
    private String inComeserial;
    /**
     * 借据退款金额
     */
    private Integer refundedAmount;
    /**
     * 退款成功渠道
     */
    private String refundChannel;
    /**
     * 溢缴款余额
     */
    private Integer depositBal;
    /**
     * 逾期天数
     */
    private Integer overdueDays;
    /**
     * 打标批次号
     */
    private String batchNo;
    /**
     * 优惠券信息
     */
    private String coupInfo;
    /**
     * 退款类型
     */
    private String refundType;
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
     * 资金方成本利率(保费切线)
     */
    private BigDecimal fundCostIntRate;
    /**
     * 对客利率
     */
    private BigDecimal intRate;

    /**
     *借款期数
     */
    private Integer loanTerm;
    /**
     *借款本金
     */
    private Integer loanPrin;
    /**
     * 产品
     */
    private String productCd;
    /**
     * 起息日
     */
    private Date withdrawDate;

    /**
     * 原业务流水号
     */
    private String oriBizSerial;


}
