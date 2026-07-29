package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.Date;

/**
 * 子分期
 * @author zfl
 * @date 2025/5/13 10:16
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "cls_sub_term")
public class ClsSubTermEntity extends BaseEntity {
    @Basic
    @Column(name = "term_id", nullable = false, length = 45)
    private String termId;

    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;

    @Basic
    @Column(name = "sub_bill_no", nullable = false, length = 45)
    private String subBillNo;

    @Basic
    @Column(name = "main_bill_no", nullable = false, length = 45)
    private String mainBillNo;

    @Basic
    @Column(name = "term_no", nullable = false)
    private Integer termNo;

    @Basic
    @Column(name = "pmt_due_date", nullable = false)
    private Date pmtDueDate;

    @Basic
    @Column(name = "grace_date", nullable = false)
    private Date graceDate;

    @Basic
    @Column(name = "term_status", nullable = false, length = 1)
    private String termStatus;

    @Basic
    @Column(name = "orig_schd_prin", nullable = false)
    private int origSchdPrin;

    @Basic
    @Column(name = "orig_schd_int", nullable = false)
    private int origSchdInt;

    @Basic
    @Column(name = "orig_schd_guar_fee", nullable = false)
    private int origSchdGuarFee;

    @Basic
    @Column(name = "orig_schd_pen")
    private Integer origSchdPen;

    @Basic
    @Column(name = "orig_schd_pre_fee")
    private Integer origSchdPreFee;

    @Basic
    @Column(name = "orig_schd_amt", nullable = false)
    private int origSchdAmt;

    @Basic
    @Column(name = "schd_total_prin", nullable = false)
    private int schdTotalPrin;

    /**
     * 累计罚息
     */
    @Basic
    @Column(name = "acru_pen")
    private Integer acruPen;

    @Basic
    @Column(name = "schd_total_int", nullable = false)
    private int schdTotalInt;

    @Basic
    @Column(name = "schd_total_guar_fee", nullable = false)
    private int schdTotalGuarFee;

    @Basic
    @Column(name = "schd_total_pen", nullable = false)
    private int schdTotalPen;

    @Basic
    @Column(name = "schd_total_pre_fee", nullable = false)
    private int schdTotalPreFee;

    @Basic
    @Column(name = "schd_total_amt", nullable = false)
    private int schdTotalAmt;

    @Basic
    @Column(name = "coup_prin")
    private Integer coupPrin;

    @Basic
    @Column(name = "coup_int")
    private Integer coupInt;

    @Basic
    @Column(name = "coup_guar_fee")
    private Integer coupGuarFee;

    @Basic
    @Column(name = "coup_amt")
    private Integer coupAmt;

    @Basic
    @Column(name = "adj_prin")
    private Integer adjPrin;

    @Basic
    @Column(name = "adj_int")
    private Integer adjInt;

    @Basic
    @Column(name = "adj_guar_fee")
    private Integer adjGuarFee;

    @Basic
    @Column(name = "adj_pen")
    private Integer adjPen;

    @Basic
    @Column(name = "adj_pre_fee")
    private Integer adjPreFee;

    @Basic
    @Column(name = "adj_amt")
    private Integer adjAmt;

    @Basic
    @Column(name = "paid_prin")
    private Integer paidPrin;

    @Basic
    @Column(name = "paid_int")
    private Integer paidInt;

    @Basic
    @Column(name = "paid_pen")
    private Integer paidPen;

    @Basic
    @Column(name = "paid_guarantee_fee")
    private Integer paidGuaranteeFee;

    @Basic
    @Column(name = "paid_pre_fee")
    private Integer paidPreFee;

    @Basic
    @Column(name = "paid_amt")
    private Integer paidAmt;

    @Basic
    @Column(name = "unpaid_prin")
    private Integer unpaidPrin;

    @Basic
    @Column(name = "unpaid_int")
    private Integer unpaidInt;

    @Basic
    @Column(name = "unpaid_guar_fee")
    private Integer unpaidGuarFee;

    @Basic
    @Column(name = "unpaid_pen")
    private Integer unpaidPen;

    @Basic
    @Column(name = "unpaid_pre_fee")
    private Integer unpaidPreFee;

    @Basic
    @Column(name = "unpaid_amt")
    private Integer unpaidAmt;

    @Basic
    @Column(name = "paid_out_time")
    private Date paidOutTime;

    @Basic
    @Column(name = "accting_int")
    private Integer acctingInt;

    @Basic
    @Column(name = "accting_pen")
    private Integer acctingPen;

    @Basic
    @Column(name = "refund_int")
    private Integer refundInt;

    @Basic
    @Column(name = "refund_prin")
    private Integer refundPrin;

    @Basic
    @Column(name = "refund_guar_fee")
    private Integer refundGuarFee;

    @Basic
    @Column(name = "return_deposit_bal")
    private Integer returnDepositBal;

    @Basic
    @Column(name = "deduct_flag", nullable = false, columnDefinition = "CHAR(1) DEFAULT 'N'")
    private String deductFlag;

    @Basic
    @Column(name = "out_account", length = 1)
    private String outAccount;

    @Basic
    @Column(name = "compensated", length = 1)
    private String compensated;

    @Basic
    @Column(name = "bank", length = 45)
    private String bank;

    @Basic
    @Column(name = "asset_id", length = 45)
    private String assetId;

    @Basic
    @Column(name = "out_account_at")
    private Date outAccountAt;
}
