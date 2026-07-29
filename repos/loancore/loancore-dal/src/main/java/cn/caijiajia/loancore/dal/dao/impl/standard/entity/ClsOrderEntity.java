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
@Table(name = "cls_order")
public class ClsOrderEntity extends BaseEntity {
    @Basic
    @Column(name = "org", nullable = false, length = 12)
    private String org;
    @Basic
    @Column(name = "order_id", nullable = false, length = 64)
    private String orderId;
    @Basic
    @Column(name = "cust_id", nullable = false, length = 36)
    private String custId;
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "product_cd", nullable = false, length = 32)
    private String productCd;
    @Basic
    @Column(name = "loan_acct_no", nullable = true, length = 32)
    private String loanAcctNo;
    @Basic
    @Column(name = "bill_no", nullable = true, length = 45)
    private String billNo;
    @Basic
    @Column(name = "stmt_no", nullable = true, length = 6)
    private String stmtNo;
    @Basic
    @Column(name = "pay_channel", nullable = true, length = 64)
    private String payChannel;
    @Basic
    @Column(name = "order_type", nullable = false, length = 32)
    private String orderType;
    @Basic
    @Column(name = "order_amt", nullable = true, precision = 0)
    private Integer orderAmt;
    @Basic
    @Column(name = "order_status", nullable = false, length = 1)
    private String orderStatus;
    @Basic
    @Column(name = "deal_amt", nullable = false, precision = 0)
    private int dealAmt;
    @Basic
    @Temporal(value = TemporalType.TIMESTAMP)
    @Column(name = "deal_time", nullable = true)
    private Date dealTime;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "setup_date", nullable = false)
    private Date setupDate;
    @Basic
    @Temporal(value = TemporalType.DATE)
    @Column(name = "post_date", nullable = true)
    private Date postDate;
    @Basic
    @Column(name = "posting_flag", nullable = false, length = 3)
    private String postingFlag;
    @Basic
    @Column(name = "resp_code", nullable = true, length = 12)
    private String respCode;
    @Basic
    @Column(name = "resp_memo", nullable = true, length = 512)
    private String respMemo;
    @Basic
    @Column(name = "orig_order_id", nullable = true, length = 64)
    private String origOrderId;
    @Basic
    @Column(name = "coup_info", nullable = true, length = 1000)
    private String coupInfo;
    @Basic
    @Column(name = "repay_info", nullable = true)
    @Lob
    private String repayInfo;
    @Basic
    @Column(name = "ext_biz_order_id", nullable = true, length = 64)
    private String extBizOrderId;
    @Basic
    @Column(name = "ext_order_type", nullable = true, length = 32)
    private String extOrderType;
    @Basic
    @Column(name = "lock_term_details", nullable = true)
    @Lob
    private String lockTermDetails;

}
