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
 * 子订单变更日志
 *
 * @author zfl
 * @date 2025/5/13 10:24
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "cls_sub_loan_log")
public class ClsSubLoanLogEntity extends BaseEntity {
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
    @Column(name = "pre_loan_status", length = 32)
    private String preLoanStatus;

    @Basic
    @Column(name = "post_loan_status", nullable = false, length = 32)
    private String postLoanStatus;

    @Basic
    @Column(name = "bank", length = 32)
    private String bank;

    @Basic
    @Column(name = "asset_id", length = 32)
    private String assetId;

    @Basic
    @Column(name = "repay_amount")
    private Integer repayAmount;

    @Basic
    @Column(name = "channel", length = 64)
    private String channel;

    @Basic
    @Column(name = "in_comeserial", length = 64)
    private String inComeSerial;

    @Basic
    @Column(name = "trans_date")
    private Date transDate;

    @Basic
    @Column(name = "loan_type", nullable = false, length = 50)
    private String loanType;

    @Basic
    @Column(name = "ext_info", columnDefinition = "text")
    private String extInfo;

    @Basic
    @Column(name = "adjust_term", length = 200)
    private String adjustTerm;
}
