package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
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
@Table(name = "cls_loan_reg")
public class ClsLoanRegEntity extends BaseEntity {
    @Basic
    @Column(name = "org", nullable = false, length = 12)
    private String org;
    @Basic
    @Column(name = "loan_reg_id", nullable = false, length = 32)
    private String loanRegId;
    @Basic
    @Column(name = "ex_biz_order_id", nullable = false, length = 64)
    private String exBizOrderId;
    @Basic
    @Column(name = "cust_id", nullable = false, length = 36)
    private String custId;
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "loan_acct_no", nullable = false, length = 32)
    private String loanAcctNo;
    @Basic
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;
    @Basic
    @Column(name = "order_id", nullable = true, length = 64)
    private String orderId;
    @Basic
    @Column(name = "product_cd", nullable = false, length = 32)
    private String productCd;
    @Basic
    @Column(name = "product_sub_cd", nullable = false, length = 80)
    private String productSubCd;
    @Basic
    @Column(name = "business_type", nullable = true, length = 45)
    private String businessType;
    @Basic
    @Column(name = "loan_prin", nullable = false, precision = 0)
    private int loanPrin;
    @Basic
    @Column(name = "lending_amt", nullable = false, precision = 0)
    private int lendingAmt;
    @Basic
    @Column(name = "withdraw_amt", nullable = false, precision = 0)
    private int withdrawAmt;
    @Basic
    @Column(name = "repay_method", nullable = false, length = 2)
    private String repayMethod;
    @Basic
    @Column(name = "loan_action", nullable = false, length = 1)
    private String loanAction;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "action_date", nullable = false)
    private Date actionDate;
    @Basic
    @Column(name = "loan_reg_status", nullable = false, length = 1)
    private String loanRegStatus;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "setup_date", nullable = false)
    private Date setupDate;
    @Basic
    @Column(name = "bank", nullable = true, length = 45)
    private String bank;
    @Basic
    @Column(name = "asset_id", nullable = true, length = 45)
    private String assetId;
    @Basic
    @Column(name = "opt_reason", nullable = true, length = 32)
    private String optReason;
    @Basic
    @Column(name = "opt_memo", nullable = true, length = 400)
    private String optMemo;
    @Basic
    @Column(name = "bank_card_id", nullable = true, length = 50)
    private String bankCardId;
    @Basic
    @Column(name = "channel", nullable = true, length = 20)
    private String channel;

}
