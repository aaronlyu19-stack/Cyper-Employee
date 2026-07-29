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
@Table(name = "cls_term_ext")
public class ClsTermExtEntity extends BaseEntity {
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
    @Column(name = "origin_rebate_amt", nullable = true)
    private Integer originRebateAmt;
    @Basic
    @Column(name = "origin_rebate_prin", nullable = true)
    private Integer originRebatePrin;
    @Basic
    @Column(name = "origin_rebate_int", nullable = true)
    private Integer originRebateInt;
    @Basic
    @Column(name = "origin_rebate_guar_fee", nullable = true)
    private Integer originRebateGuarFee;
    @Basic
    @Column(name = "origin_rebate_pre_fee", nullable = true)
    private Integer originRebatePreFee;
    @Basic
    @Column(name = "schd_total_rebate_amt", nullable = true)
    private Integer schdTotalRebateAmt;
    @Basic
    @Column(name = "schd_total_rebate_prin", nullable = true)
    private Integer schdTotalRebatePrin;
    @Basic
    @Column(name = "schd_total_rebate_int", nullable = true)
    private Integer schdTotalRebateInt;
    @Basic
    @Column(name = "schd_total_rebate_guar_fee", nullable = true)
    private Integer schdTotalRebateGuarFee;
    @Basic
    @Column(name = "schd_total_rebate_pre_fee", nullable = true)
    private Integer schdTotalRebatePreFee;
    @Basic
    @Column(name = "rebated_amt", nullable = true)
    private Integer rebatedAmt;
    @Basic
    @Column(name = "rebated_prin", nullable = true)
    private Integer rebatedPrin;
    @Basic
    @Column(name = "rebated_int", nullable = true)
    private Integer rebatedInt;
    @Basic
    @Column(name = "rebated_guar_fee", nullable = true)
    private Integer rebatedGuarFee;
    @Basic
    @Column(name = "rebated_pre_fee", nullable = true)
    private Integer rebatedPreFee;
    @Basic
    @Column(name = "orig_schd_guar_fee_in", nullable = true)
    private Integer origSchdGuarFeeIn;
    @Basic
    @Column(name = "orig_schd_guar_fee_out", nullable = true)
    private Integer origSchdGuarFeeOut;
    @Basic
    @Column(name = "schd_guarantee_fee_in", nullable = true)
    private Integer schdGuaranteeFeeIn;
    @Basic
    @Column(name = "schd_guarantee_fee_out", nullable = true)
    private Integer schdGuaranteeFeeOut;
    @Basic
    @Column(name = "schd_total_guar_fee_in", nullable = true)
    private Integer schdTotalGuarFeeIn;
    @Basic
    @Column(name = "schd_total_guar_fee_out", nullable = true)
    private Integer schdTotalGuarFeeOut;
    @Basic
    @Column(name = "coup_guar_fee_in", nullable = true)
    private Integer coupGuarFeeIn;
    @Basic
    @Column(name = "coup_guar_fee_out", nullable = true)
    private Integer coupGuarFeeOut;
    @Basic
    @Column(name = "adj_guar_fee_in", nullable = true)
    private Integer adjGuarFeeIn;
    @Basic
    @Column(name = "adj_guar_fee_out", nullable = true)
    private Integer adjGuarFeeOut;
    @Basic
    @Column(name = "adjust_change_amt", nullable = true)
    private Integer adjustChangeAmt;
    @Basic
    @Column(name = "paid_guarantee_fee_in", nullable = true)
    private Integer paidGuaranteeFeeIn;
    @Basic
    @Column(name = "paid_guarantee_fee_out", nullable = true)
    private Integer paidGuaranteeFeeOut;
    @Basic
    @Column(name = "unpaid_guar_fee_in", nullable = true)
    private Integer unpaidGuarFeeIn;
    @Basic
    @Column(name = "unpaid_guar_fee_out", nullable = true)
    private Integer unpaidGuarFeeOut;
    @Basic
    @Column(name = "ori_accting_int", nullable = true)
    private Integer oriAcctingInt;
    @Basic
    @Column(name = "adj_accting_int", nullable = true)
    private Integer adjAcctingInt;
    @Basic
    @Column(name = "un_accting_int", nullable = true)
    private Integer unAcctingInt;
    @Basic
    @Column(name = "ori_un_accting_int", nullable = true)
    private Integer oriUnAcctingInt;
    @Basic
    @Column(name = "adj_un_accting_int", nullable = true)
    private Integer adjUnAcctingInt;

}
