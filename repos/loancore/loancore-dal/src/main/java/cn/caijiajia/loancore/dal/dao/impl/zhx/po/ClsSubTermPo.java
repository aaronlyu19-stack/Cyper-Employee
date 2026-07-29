package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 对客子期供信息表
 * Description: 对客子期供信息表
 * Copyright: 数禾科技 Copyright(c) 2025-03-25
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_sub_term")
public class ClsSubTermPo extends BasePo {
    /**
     * 借据期供编号
     */
    private String termId;
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 借据编号
     */
    private String subBillNo;
    /**
     * 主借据编号
     */
    private String mainBillNo;
    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 到期还款日
     */
    private Date pmtDueDate;
    /**
     * 宽限日
     */
    private Date graceDate;
    /**
     * 期供状态
     */
    private String termStatus;
    /**
     * 放款原始本金
     */
    private Integer origSchdPrin;
    /**
     * 放款原始利息
     */
    private Integer origSchdInt;
    /**
     * 放款原始担保费
     */
    private Integer origSchdGuarFee;
    /**
     * 原始罚息
     */
    private Integer origSchdPen;
    /**
     * 原始提前结清手续费
     */
    private Integer origSchdPreFee;
    /**
     * 放款原始总应收
     */
    private Integer origSchdAmt;
    /**
     * 应还本金
     */
    private Integer schdTotalPrin;
    /**
     * 应还利息
     */
    private Integer schdTotalInt;
    /**
     * 应还担保费
     */
    private Integer schdTotalGuarFee;
    /**
     * 应还罚息
     */
    private Integer schdTotalPen;
    /**
     * 应还提前结清手续费
     */
    private Integer schdTotalPreFee;
    /**
     * 应还总金额
     */
    private Integer schdTotalAmt;
    /**
     * 优惠本金
     */
    private Integer coupPrin;
    /**
     * 优惠利息
     */
    private Integer coupInt;
    /**
     * 优惠担保费
     */
    private Integer coupGuarFee;
    /**
     * 优惠金额
     */
    private Integer coupAmt;
    /**
     * 本金调整金额
     */
    private Integer adjPrin;
    /**
     * 利息调整金额
     */
    private Integer adjInt;
    /**
     * 担保费调整金额
     */
    private Integer adjGuarFee;
    /**
     * 罚息调整金额
     */
    private Integer adjPen;
    /**
     * 调整提前结清手续费
     */
    private Integer adjPreFee;
    /**
     * 调整总金额
     */
    private Integer adjAmt;
    /**
     * 已还本金
     */
    private Integer paidPrin;
    /**
     * 已还利息
     */
    private Integer paidInt;
    /**
     * 已还罚息
     */
    private Integer paidPen;
    /**
     * 已还担保费
     */
    private Integer paidGuaranteeFee;
    /**
     * 已还提前结清手续费
     */
    private Integer paidPreFee;
    /**
     * 已还金额
     */
    private Integer paidAmt;
    /**
     * 未还本金
     */
    private Integer unpaidPrin;
    /**
     * 未还利息
     */
    private Integer unpaidInt;
    /**
     * 未还担保费
     */
    private Integer unpaidGuarFee;
    /**
     * 未还罚息
     */
    private Integer unpaidPen;
    /**
     * 未还提前结清手续费
     */
    private Integer unpaidPreFee;
    /**
     * 未还总金额
     */
    private Integer unpaidAmt;
    /**
     * 结清时间
     */
    private Date paidOutTime;
    /**
     * 计提利息
     */
    private Integer acctingInt;
    /**
     * 计提罚息
     */
    private Integer acctingPen;
    /**
     * 退货利息
     */
    private Integer refundInt;
    /**
     * 退货本金
     */
    private Integer refundPrin;
    /**
     * 当期退货担保费
     */
    private Integer refundGuarFee;
    /**
     * 退货溢缴款
     */
    private Integer returnDepositBal;
    /**
     * 扣款中标识
     */
    private String deductFlag;
    /**
     * 是否出账
     */
    private String outAccount;
    /**
     * 是否代偿
     */
    private String compensated;
    /**
     *  资金方
     */
    private String bank;
    /**
     * 资产编码
     */
    private String assetId;
    /**
     * 出账日期
     */
    private Date outAccountAt;
}
