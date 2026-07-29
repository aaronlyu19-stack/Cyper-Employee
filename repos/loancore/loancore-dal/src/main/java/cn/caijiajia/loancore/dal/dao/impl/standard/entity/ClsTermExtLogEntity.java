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
@Table(name = "cls_term_ext_log")
public class ClsTermExtLogEntity extends BaseEntity {
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;
    @Basic
    @Column(name = "term_id", nullable = false, length = 50)
    private String termId;
    @Basic
    @Column(name = "adjust_type", nullable = false, length = 24)
    private String adjustType;
    @Basic
    @Column(name = "adjust_id", nullable = false, length = 64)
    private String adjustId;
    @Basic
    @Column(name = "log_union_id", nullable = false, length = 36)
    private String logUnionId;
    @Basic
    @Column(name = "orig_schd_guar_fee_in", nullable = true)
    private Integer origSchdGuarFeeIn;
    @Basic
    @Column(name = "orig_schd_guar_fee_out", nullable = true)
    private Integer origSchdGuarFeeOut;
    @Basic
    @Column(name = "pre_schd_total_guar_fee_in", nullable = true)
    private Integer preSchdTotalGuarFeeIn;
    @Basic
    @Column(name = "post_schd_total_guar_fee_in", nullable = true)
    private Integer postSchdTotalGuarFeeIn;
    @Basic
    @Column(name = "pre_schd_total_guar_fee_out", nullable = true)
    private Integer preSchdTotalGuarFeeOut;
    @Basic
    @Column(name = "post_schd_total_guar_fee_out", nullable = true)
    private Integer postSchdTotalGuarFeeOut;
    @Basic
    @Column(name = "pre_coup_guar_fee_in", nullable = true)
    private Integer preCoupGuarFeeIn;
    @Basic
    @Column(name = "post_coup_guar_fee_in", nullable = true)
    private Integer postCoupGuarFeeIn;
    @Basic
    @Column(name = "pre_coup_guar_fee_out", nullable = true)
    private Integer preCoupGuarFeeOut;
    @Basic
    @Column(name = "post_coup_guar_fee_out", nullable = true)
    private Integer postCoupGuarFeeOut;
    @Basic
    @Column(name = "pre_unpaid_guar_fee_in", nullable = true)
    private Integer preUnpaidGuarFeeIn;
    @Basic
    @Column(name = "post_unpaid_guar_fee_in", nullable = true)
    private Integer postUnpaidGuarFeeIn;
    @Basic
    @Column(name = "pre_unpaid_guar_fee_out", nullable = true)
    private Integer preUnpaidGuarFeeOut;
    @Basic
    @Column(name = "post_unpaid_guar_fee_out", nullable = true)
    private Integer postUnpaidGuarFeeOut;
    @Column(name = "term_log_id", nullable = false, length = 36)
    private String termLogId;
    @Basic
    @Column(name = "pre_un_accting_int", nullable = false)
    private Integer preUnAcctingInt;
    @Basic
    @Column(name = "post_un_accting_int", nullable = false)
    private Integer postUnAcctingInt;
    @Basic
    @Column(name = "post_adj_accting_int", nullable = false)
    private Integer postAdjAcctingInt;
    @Basic
    @Column(name = "pre_ori_un_accting_int", nullable = false)
    private Integer preOriUnAcctingInt;
    @Basic
    @Column(name = "pre_adj_accting_int", nullable = false)
    private Integer preAdjAcctingInt;
    @Basic
    @Column(name = "post_ori_un_accting_int", nullable = false)
    private Integer postOriUnAcctingInt;
    @Basic
    @Column(name = "pre_adj_un_accting_int", nullable = false)
    private Integer preAdjUnAcctingInt;
    @Basic
    @Column(name = "post_adj_un_accting_int", nullable = false)
    private Integer postAdjUnAcctingInt;
    @Basic
    @Column(name = "pre_ori_accting_int", nullable = false)
    private Integer preOriAcctingInt;
    @Basic
    @Column(name = "post_ori_accting_int", nullable = false)
    private Integer postOriAcctingInt;
}
