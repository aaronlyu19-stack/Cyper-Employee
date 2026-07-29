package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.CompensateStatus;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.TermStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 子分期变更日志
 * @author zfl
 * @date 2025/5/13 14:13
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SubTermLogDO extends BaseDO{

    /**
     * 关联编号
     */
    private String logUnionId;
    /**
     * 外部业务流水号
     */
    private String adjustId;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 借据期供编号
     */
    private String termId;
    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 分期调整类型
     */
    private LoanEventEnum adjustType;
    /**
     * 借据编号
     */
    private String subBillNo;
    /**
     * 原始期供状态
     */
    private TermStatus preTermStatus;
    /**
     * 当前期供状态
     */
    private TermStatus postTermStatus;
    /**
     * 原始期供出账状态
     */
    private Indicator preTermOutAccount;
    /**
     * 当前期供状态
     */
    private Indicator postTermOutAccount;
    /**
     * 原始期供代偿状态
     */
    private CompensateStatus preTermCompensatory;
    /**
     * 当前期供代偿状态
     */
    private CompensateStatus postTermCompensatory;
    /**
     * 还款场景
     */
    private String repayScene;
    /**
     * 到期还款日
     */
    private LocalDate pmtDueDate;
    /**
     * 宽限日
     */
    private LocalDate graceDate;
    /**
     * 还款渠道
     */
    private String payChannel;
    /**
     * 初始应还本金前值
     */
    private Integer preOrigSchdPrin;
    /**
     * 初始应还本金(后值)
     */
    private Integer postOrigSchdPrin;
    /**
     * 初始应还本金调整值
     */
    private Integer origSchdPrinAdjust;
    /**
     * 初始应还利息(前值)
     */
    private Integer preOrigSchdInt;
    /**
     * 初始应还利息(后值)
     */
    private Integer postOrigSchdInt;
    /**
     * 初始应还利息调整值
     */
    private Integer origSchdIntAdjust;
    /**
     * 初始应还担保费(前值)
     */
    private Integer preOrigSchdGuarFee;
    /**
     * 初始应还担保费(后值)
     */
    private Integer postOrigSchdGuarFee;
    /**
     * 初始应还担保费调整值
     */
    private Integer origSchdGuarFeeAdjust;
    /**
     * 初始应还罚息(前值)
     */
    private Integer preOrigSchdPen;
    /**
     * 初始应还罚息(后值)
     */
    private Integer postOrigSchdPen;
    /**
     * 初始应还罚息调整值
     */
    private Integer origSchdPenAdjust;
    /**
     * 初始应还提前结清手续费(前值)
     */
    private Integer preOrigSchdPreFee;
    /**
     * 初始应还提前结清手续费(后值)
     */
    private Integer postOrigSchdPreFee;
    /**
     * 初始应还提前结清手续费调整值
     */
    private Integer origSchdPreFeeAdjust;
    /**
     * 已还本金(前值)
     */
    private Integer prePaidPrin;
    /**
     * 当前已还本金
     */
    private Integer postPaidPrin;
    /**
     * 已还本金调整值
     */
    private Integer paidPrinAdjust;
    /**
     * 已还利息(前值)
     */
    private Integer prePaidInt;
    /**
     * 当前已还利息
     */
    private Integer postPaidInt;
    /**
     * 已还利息调整值
     */
    private Integer paidIntAdjust;
    /**
     * 已还罚息(前值)
     */
    private Integer prePaidPen;
    /**
     * 当前已还罚息
     */
    private Integer postPaidPen;
    /**
     * 已还罚息调整值
     */
    private Integer paidPenAdjust;
    /**
     * 已还担保费(前值)
     */
    private Integer prePaidGuarFee;
    /**
     * 当前已还担保费
     */
    private Integer postPaidGuaranteeFee;
    /**
     * 已还担保费调整值
     */
    private Integer paidGuarFeeAdjust;
    /**
     * 已还提前结清手续费(前值)
     */
    private Integer prePaidPreFee;
    /**
     * 已还提前结清手续费
     */
    private Integer postPaidPreFee;
    /**
     * 已还提前结清手续费调整值
     */
    private Integer paidPreFeeAdjust;
    /**
     * 原始应还总本金
     */
    private Integer preSchdTotalPrin;
    /**
     * 当前应还总本金
     */
    private Integer postSchdTotalPrin;
    /**
     * 应还本金调整值
     */
    private Integer schdTotalPrinAdjust;
    /**
     * 原始应还总利息
     */
    private Integer preSchdTotalInt;
    /**
     * 当前应还总利息
     */
    private Integer postSchdTotalInt;
    /**
     * 应还利息调整值
     */
    private Integer schdTotalIntAdjust;
    /**
     * 原始应还总担保费
     */
    private Integer preSchdTotalGuarFee;
    /**
     * 当前应还总担保费
     */
    private Integer postSchdTotalGuarFee;
    /**
     * 应还担保费调整值
     */
    private Integer schdTotalGuarFeeAdjust;
    /**
     * 原始应还总罚息
     */
    private Integer preSchdTotalPen;
    /**
     * 当前应还总罚息
     */
    private Integer postSchdTotalPen;
    /**
     * 应还罚息调整值
     */
    private Integer schdTotalPenAdjust;
    /**
     * 原始应还提前结清手续费(前值)
     */
    private Integer preSchdTotalPreFee;
    /**
     * 原始应还提前结清手续费(后值)
     */
    private Integer postSchdTotalPreFee;
    /**
     * 应还提前结清手续费调整值
     */
    private Integer schdTotalPreFeeAdjust;
    /**
     * 原始未还总本金
     */
    private Integer preUnpaidPrin;
    /**
     * 当前未还总本金
     */
    private Integer postUnpaidPrin;
    /**
     * 未还本金调整值
     */
    private Integer unpaidPrinAdjust;
    /**
     * 原始未还总利息
     */
    private Integer preUnpaidInt;
    /**
     * 当前未还总利息
     */
    private Integer postUnpaidInt;
    /**
     * 未还利息调整值
     */
    private Integer unpaidIntAdjust;
    /**
     * 原始未还担保费
     */
    private Integer preUnpaidGuarFee;
    /**
     * 当前未还总担保费
     */
    private Integer postUnpaidGuarFee;
    /**
     * 未还担保费调整值
     */
    private Integer unpaidGuarFeeAdjust;
    /**
     * 原始未还总罚息
     */
    private Integer preUnpaidPen;
    /**
     * 当前未还总罚息
     */
    private Integer postUnpaidPen;
    /**
     * 未还罚息调整值
     */
    private Integer unpaidPenAdjust;
    /**
     * 原始未还提前结清手续费
     */
    private Integer preUnpaidPreFee;
    /**
     * 当前未还提前结清手续费
     */
    private Integer postUnpaidPreFee;
    /**
     * 未还提前结清手续费调整值
     */
    private Integer unpaidPreFeeAdjust;
    /**
     * 优惠券抵用利息冲销
     */
    private Integer adjustCouponFeeReverse;
    /**
     * 优惠券抵用担保费冲销
     */
    private Integer adjustCouponWarrantyFeeReverse;
    /**
     * 分期还款金额
     */
    private Integer termRepayAmt;
    /**
     * 交易时间
     */
    private LocalDateTime transTime;
    /**
     * 原始优惠本金
     */
    private Integer preCoupPrin;
    /**
     * 当前优惠本金
     */
    private Integer postCoupPrin;
    /**
     * 原始优惠利息
     */
    private Integer preCoupInt;
    /**
     * 当前优惠利息
     */
    private Integer postCoupInt;
    /**
     * 原始优惠担保费
     */
    private Integer preCoupGuarFee;
    /**
     * 当前优惠担保费
     */
    private Integer postCoupGuarFee;
    /**
     * 优惠罚息(前值)
     */
    private Integer preCoupPen;
    /**
     * 优惠罚息(后值)
     */
    private Integer postCoupPen;
    /**
     * 优惠提前结清手续费(前值)
     */
    private Integer preCoupPreFee;
    /**
     * 优惠提前结清手续费(后值)
     */
    private Integer postCoupPreFee;
    /**
     * 计提利息(前值)
     */
    private Integer preAcctingInt;
    /**
     * 计提利息(后值)
     */
    private Integer postAcctingInt;
    /**
     * 优惠本金调整值
     */
    private Integer coupPrinAdjust;
    /**
     * 优惠利息调整值
     */
    private Integer coupIntAdjust;
    /**
     * 优惠担保费调整值
     */
    private Integer coupGuarFeeAdjust;
    /**
     * 优惠罚息调整值
     */
    private Integer coupPenAdjust;
    /**
     * 优惠提前结清手续费调整值
     */
    private Integer coupPreFeeAdjust;
    /**
     * 当前本金调整金额(前值)
     */
    private Integer preAdjPrin;
    /**
     * 当前本金调整金额
     */
    private Integer postAdjPrin;
    /**
     * 调整本金调整值
     */
    private Integer adjPrinAdjust;
    /**
     * 当前利息调整金额(前值)
     */
    private Integer preAdjInt;
    /**
     * 当前利息调整金额
     */
    private Integer postAdjInt;
    /**
     * 调整利息调整值
     */
    private Integer adjIntAdjust;
    /**
     * 当前担保费调整金额(前值)
     */
    private Integer preAdjGuarFee;
    /**
     * 当前担保费调整金额
     */
    private Integer postAdjGuarFee;
    /**
     * 调整担保费调整值
     */
    private Integer adjGuarFeeAdjust;
    /**
     * 当前罚息调整金额(前值)
     */
    private Integer preAdjPen;
    /**
     * 当前罚息调整金额
     */
    private Integer postAdjPen;
    /**
     * 调整罚息调整值
     */
    private Integer adjPenAdjust;
    /**
     * 调整提前结清手续费(前值)
     */
    private Integer preAdjPreFee;
    /**
     * 调整提前结清手续费(后值)
     */
    private Integer postAdjPreFee;
    /**
     * 调整提前结清手续费调整值
     */
    private Integer adjPreFeeAdjust;
    /**
     * 退货本金(前值)
     */
    private Integer preRefundPrin;
    /**
     * 退货本金_后值
     */
    private Integer postRefundPrin;
    /**
     * 退货本金调整值
     */
    private Integer refundPrinAdjust;
    /**
     * 退货利息前值
     */
    private Integer preRefundInt;
    /**
     * 退货利息后值
     */
    private Integer postRefundInt;
    /**
     * 退货利息调整值
     */
    private Integer refundIntAdjust;
    /**
     * 退货担保费前值
     */
    private Integer preRefundGuarFee;
    /**
     * 退货担保费后值
     */
    private Integer postRefundGuarFee;
    /**
     * 退货担保费调整值
     */
    private Integer refundGuarFeeAdjust;
    /**
     * 退货溢缴款前值
     */
    private Integer preRefundDepBal;
    /**
     * 退货溢缴款后值
     */
    private Integer postRefundDepBal;
    /**
     * 退货溢缴款调整值
     */
    private Integer refundDepBalAdjust;
    /**
     * 版本号
     */
    private Integer bizVersion;
    /**
     * 业务主键全局唯一
     */
    private String logId;
}
