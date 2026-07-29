package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "cls_loan_log")
public class ClsLoanLogEntity extends BaseEntity {
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;
    @Basic
    @Column(name = "event_id", nullable = false, length = 36)
    private Integer eventId;
    @Basic
    @Column(name = "log_union_id", nullable = false, length = 36)
    private String logUnionId;
    @Basic
    @Column(name = "adjust_id", nullable = false, length = 64)
    private String adjustId;
    @Basic
    @Column(name = "adjust_type", nullable = false, length = 24)
    private String adjustType;
    @Basic
    @Column(name = "adjust_status", nullable = false, length = 32)
    private String adjustStatus;
    @Basic
    @Column(name = "pre_overdue_status", nullable = false, length = 32)
    private String preOverdueStatus;
    @Basic
    @Column(name = "post_overdue_status", nullable = false, length = 32)
    private String postOverdueStatus;
    @Basic
    @Column(name = "pre_loan_status", nullable = false, length = 32)
    private String preLoanStatus;
    @Basic
    @Column(name = "post_loan_status", nullable = false, length = 32)
    private String postLoanStatus;
    @Basic
    @Column(name = "pre_cutday_exceed_status", nullable = false, length = 32)
    private String preCutdayExceedStatus;
    @Basic
    @Column(name = "post_cutday_exceed_status", nullable = false, length = 32)
    private String postCutdayExceedStatus;
    @Basic
    @Column(name = "order_id", nullable = true, length = 36)
    private String orderId;
    @Basic
    @Column(name = "loan_prin", nullable = true, precision = 0)
    private Integer loanPrin;
    @Basic
    @Column(name = "biz_type", nullable = true, length = 32)
    private String bizType;
    @Basic
    @Column(name = "bank", nullable = true, length = 32)
    private String bank;
    @Basic
    @Column(name = "product_cd", nullable = true, length = 32)
    private String productCd;
    @Basic
    @Column(name = "init_term", nullable = true)
    private Integer initTerm;
    @Basic
    @Column(name = "int_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal intRate;
    @Basic
    @Temporal(value = TemporalType.TIMESTAMP)
    @Column(name = "lending_date", nullable = true)
    private Date lendingDate;
    @Basic
    @Temporal(value = TemporalType.TIMESTAMP)
    @Column(name = "order_create_time", nullable = true)
    private Date orderCreateTime;
    @Basic
    @Column(name = "asset_id", nullable = true, length = 32)
    private String assetId;
    @Basic
    @Column(name = "lend_fund_id", nullable = true, length = 32)
    private String lendFundId;
    @Basic
    @Column(name = "refunded_amount", nullable = true, precision = 0)
    private Integer refundedAmount;
    @Basic
    @Column(name = "refund_channel", nullable = true, length = 200)
    private String refundChannel;
    @Basic
    @Column(name = "deposit_bal", nullable = true, precision = 0)
    private Integer depositBal;
    @Basic
    @Column(name = "repay_amount", nullable = true, precision = 0)
    private Integer repayAmount;
    @Basic
    @Column(name = "channel", nullable = true, length = 64)
    private String channel;
    @Basic
    @Column(name = "in_comeserial", nullable = true, length = 64)
    private String inComeserial;
    @Basic
    @Column(name = "work_order_type", nullable = true, length = 32)
    private String workOrderType;
    @Basic
    @Column(name = "overdue_days", nullable = true)
    private Integer overdueDays;
    @Basic
    @Column(name = "batch_no", nullable = true, length = 200)
    private String batchNo;
    @Basic
    @Column(name = "coup_info", nullable = true, length = 1000)
    private String coupInfo;
    @Basic
    @Temporal(value = TemporalType.TIMESTAMP)
    @Column(name = "trans_date", nullable = true)
    private Date transDate;
    @Basic
    @Column(name = "ext_info", nullable = true)
    @Lob
    private String extInfo;
    @Basic
    @Column(name = "refund_type", nullable = true, length = 32)
    private String refundType;
    @Basic
    @Column(name = "rebate_details", nullable = true)
    @Lob
    private String rebateDetails;
    @Basic
    @Temporal(value = TemporalType.TIMESTAMP)
    @Column(name = "docking_income_date", nullable = true)
    private Date dockingIncomeDate;
    @Basic
    @Column(name = "adjust_term", nullable = true, length = 200)
    private String adjustTerm;

}
