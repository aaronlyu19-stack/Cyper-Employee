package cn.caijiajia.channelcore.components.domain.loan;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <pre>
 * 借据分期变更日志
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/26
 */
@Getter
@Setter
@ToString
public class TermLogBO {

    /**
     * 渠道uid
     */
    private String channelUid;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 渠道借据号
     */
    private String channelOrderNo;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 期数
     */
    private Integer termNo;

    /**
     * 关联编号
     */
    private String logUnionId;

    /**
     * 订单调整流水号
     */
    private String adjustId;

    /**
     * 分期调整类型
     */
    private String adjustType;

    /**
     * 到期还款日
     */
    private Date pmtDueDate;

    /**
     * 宽限日
     */
    private Date graceDate;

    /**
     * 逾期天数
     */
    private Integer overdueDays;

    /**
     * 是否展期
     */
    private String isExtend;

    /**
     * 当前余额
     */
    private BigDecimal postDueBal;

    /**
     * 还款渠道
     */
    private String payChannel;

    /**
     * 标签类型
     */
    private String tagType;

    /**
     * 打标时间
     */
    private Date tagTime;

    /**
     * 标签内容
     */
    private String tagContent;

    /**
     * 打标批次号
     */
    private String batchNo;

    /**
     * 原始期供状态
     */
    private String preTermStatus;

    /**
     * 当前期供状态
     */
    private String postTermStatus;

    /**
     * 初始应还本金前值
     */
    private BigDecimal preOrigSchdPrin;

    /**
     * 初始应还本金(后值)
     */
    private BigDecimal postOrigSchdPrin;

    /**
     * 初始应还利息(前值)
     */
    private BigDecimal preOrigSchdInt;

    /**
     * 初始应还利息(后值)
     */
    private BigDecimal postOrigSchdInt;

    /**
     * 初始应还担保费(前值)
     */
    private BigDecimal preOrigSchdGuarFee;

    /**
     * 初始应还担保费(后值)
     */
    private BigDecimal postOrigSchdGuarFee;

    /**
     * 初始应还罚息(前值)
     */
    private BigDecimal preOrigSchdPen;

    /**
     * 初始应还罚息(后值)
     */
    private BigDecimal postOrigSchdPen;

    /**
     * 初始应还复利(前值)
     */
    private BigDecimal preOrigSchdComp;

    /**
     * 初始应还复利(后置)
     */
    private BigDecimal postOrigSchdComp;

    /**
     * 初始应还违约金(前值)
     */
    private BigDecimal preOrigSchdLateFee;

    /**
     * 初始应还违约金(后值)
     */
    private BigDecimal postOrigSchdLateFee;

    /**
     * 初始应还提前结清手续费(前值)
     */
    private BigDecimal preOrigSchdPreFee;

    /**
     * 初始应还提前结清手续费(后值)
     */
    private BigDecimal postOrigSchdPreFee;

    /**
     * 已还本金(前值)
     */
    private BigDecimal prePaidPrin;

    /**
     * 当前已还本金
     */
    private BigDecimal postPaidPrin;

    /**
     * 已还利息(前值)
     */
    private BigDecimal prePaidInt;

    /**
     * 当前已还利息
     */
    private BigDecimal postPaidInt;

    /**
     * 已还罚息(前值)
     */
    private BigDecimal prePaidPen;

    /**
     * 当前已还罚息
     */
    private BigDecimal postPaidPen;

    /**
     * 已还复利(前值)
     */
    private BigDecimal prePaidComp;

    /**
     * 当前已还复利
     */
    private BigDecimal postPaidComp;

    /**
     * 已还违约金(前值)
     */
    private BigDecimal prePaidLateFee;

    /**
     * 当前已还滞纳金
     */
    private BigDecimal postPaidLateFee;

    /**
     * 已还担保费(前值)
     */
    private BigDecimal prePaidGuarFee;

    /**
     * 当前已还担保费
     */
    private BigDecimal postPaidGuaranteeFee;

    /**
     * 已还提前结清手续费(前值)
     */
    private BigDecimal prePaidPreFee;

    /**
     * 已还提前结清手续费
     */
    private BigDecimal postPaidPreFee;

    /**
     * 原始应还总本金
     */
    private BigDecimal preSchdTotalPrin;

    /**
     * 当前应还总本金
     */
    private BigDecimal postSchdTotalPrin;

    /**
     * 原始应还总利息
     */
    private BigDecimal preSchdTotalInt;

    /**
     * 当前应还总利息
     */
    private BigDecimal postSchdTotalInt;

    /**
     * 原始应还总担保费
     */
    private BigDecimal preSchdTotalGuarFee;

    /**
     * 当前应还总担保费
     */
    private BigDecimal postSchdTotalGuarFee;

    /**
     * 原始应还总罚息
     */
    private BigDecimal preSchdTotalPen;

    /**
     * 当前应还总罚息
     */
    private BigDecimal postSchdTotalPen;

    /**
     * 原始应还总复利
     */
    private BigDecimal preSchdTotalComp;

    /**
     * 当前应还总复利
     */
    private BigDecimal postSchdTotalComp;

    /**
     * 原始应还总违约金
     */
    private BigDecimal preSchdTotalLateFee;

    /**
     * 当前应还总违约金
     */
    private BigDecimal postSchdTotalLateFee;

    /**
     * 原始应还提前结清手续费(前值)
     */
    private BigDecimal preSchdTotalPreFee;

    /**
     * 原始应还提前结清手续费(后值)
     */
    private BigDecimal postSchdTotalPreFee;

    /**
     * 原始未还总本金
     */
    private BigDecimal preUnpaidPrin;

    /**
     * 当前未还总本金
     */
    private BigDecimal postUnpaidPrin;

    /**
     * 原始未还总利息
     */
    private BigDecimal preUnpaidInt;

    /**
     * 当前未还总利息
     */
    private BigDecimal postUnpaidInt;

    /**
     * 原始未还担保费
     */
    private BigDecimal preUnpaidGuarFee;

    /**
     * 当前未还总担保费
     */
    private BigDecimal postUnpaidGuarFee;

    /**
     * 原始未还总罚息
     */
    private BigDecimal preUnpaidPen;

    /**
     * 当前未还总罚息
     */
    private BigDecimal postUnpaidPen;

    /**
     * 原始未还总复利
     */
    private BigDecimal preUnpaidComp;

    /**
     * 当前未还总复利
     */
    private BigDecimal postUnpaidComp;

    /**
     * 原始未还总违约金
     */
    private BigDecimal preUnpaidLateFee;

    /**
     * 当前未还总违约金
     */
    private BigDecimal postUnpaidLateFee;

    /**
     * 原始未还提前结清手续费
     */
    private BigDecimal preUnpaidPreFee;

    /**
     * 当前未还提前结清手续费
     */
    private BigDecimal postUnpaidPreFee;

    /**
     * 原始提前结清手续费
     */
    private BigDecimal prePreFee;

    /**
     * 当前提前结清手续费
     */
    private BigDecimal postPreFee;

    /**
     * 优惠券抵用利息冲销
     */
    private BigDecimal adjustCouponFeeReverse;

    /**
     * 优惠券抵用担保费冲销
     */
    private BigDecimal adjustCouponWarrantyFeeReverse;

    /**
     * 原始分期逾期状态
     */
    private String preOverdueStatus;

    /**
     * 当前分期逾期状态
     */
    private String postOverdueStatus;

    /**
     * 分期还款金额
     */
    private BigDecimal termRepayAmt;

    /**
     * 交易时间
     */
    private Date transTime;

    /**
     * 初始应还本金调整值
     */
    private BigDecimal origSchdPrinAdjust;

    /**
     * 初始应还利息调整值
     */
    private BigDecimal origSchdIntAdjust;

    /**
     * 初始应还担保费调整值
     */
    private BigDecimal origSchdGuarFeeAdjust;

    /**
     * 初始应还罚息调整值
     */
    private BigDecimal origSchdPenAdjust;

    /**
     * 初始应还复利调整值
     */
    private BigDecimal origSchdCompAdjust;

    /**
     * 初始应还违约金调整值
     */
    private BigDecimal origSchdLateFeeAdjust;

    /**
     * 初始应还提前结清手续费调整值
     */
    private BigDecimal origSchdPreFeeAdjust;

    /**
     * 应还本金调整值
     */
    private BigDecimal schdTotalPrinAdjust;

    /**
     * 应还利息调整值
     */
    private BigDecimal schdTotalIntAdjust;

    /**
     * 应还担保费调整值
     */
    private BigDecimal schdTotalGuarFeeAdjust;

    /**
     * 应还罚息调整值
     */
    private BigDecimal schdTotalPenAdjust;

    /**
     * 应还复利调整值
     */
    private BigDecimal schdTotalCompAdjust;

    /**
     * 应还违约金调整值
     */
    private BigDecimal schdTotalLateFeeAdjust;

    /**
     * 应还提前结清手续费调整值
     */
    private BigDecimal schdTotalPreFeeAdjust;

    /**
     * 已还本金调整值
     */
    private BigDecimal paidPrinAdjust;

    /**
     * 已还利息调整值
     */
    private BigDecimal paidIntAdjust;

    /**
     * 已还担保费调整值
     */
    private BigDecimal paidGuarFeeAdjust;

    /**
     * 已还罚息调整值
     */
    private BigDecimal paidPenAdjust;

    /**
     * 已还复利调整值
     */
    private BigDecimal paidCompAdjust;

    /**
     * 已还违约金调整值
     */
    private BigDecimal paidLateFeeAdjust;

    /**
     * 已还提前结清手续费调整值
     */
    private BigDecimal paidPreFeeAdjust;

    /**
     * 未还本金调整值
     */
    private BigDecimal unpaidPrinAdjust;

    /**
     * 未还利息调整值
     */
    private BigDecimal unpaidIntAdjust;

    /**
     * 未还担保费调整值
     */
    private BigDecimal unpaidGuarFeeAdjust;

    /**
     * 未还罚息调整值
     */
    private BigDecimal unpaidPenAdjust;

    /**
     * 未还复利调整值
     */
    private BigDecimal unpaidCompAdjust;

    /**
     * 未还违约金调整值
     */
    private BigDecimal unpaidLateFeeAdjust;

    /**
     * 未还提前结清手续费调整值
     */
    private BigDecimal unpaidPreFeeAdjust;

    /**
     * 原始优惠本金
     */
    private BigDecimal preCoupPrin;

    /**
     * 当前优惠本金
     */
    private BigDecimal postCoupPrin;

    /**
     * 原始优惠利息
     */
    private BigDecimal preCoupInt;

    /**
     * 当前优惠利息
     */
    private BigDecimal postCoupInt;

    /**
     * 原始优惠担保费
     */
    private BigDecimal preCoupGuarFee;

    /**
     * 当前优惠担保费
     */
    private BigDecimal postCoupGuarFee;

    /**
     * 优惠罚息(前值)
     */
    private BigDecimal preCoupPen;

    /**
     * 优惠罚息(后值)
     */
    private BigDecimal postCoupPen;

    /**
     * 优惠复利(前值)
     */
    private BigDecimal preCoupComp;

    /**
     * 优惠复利(后值)
     */
    private BigDecimal postCoupComp;

    /**
     * 优惠违约金(前值)
     */
    private BigDecimal preCoupLateFee;

    /**
     * 优惠违约金(后值）
     */
    private BigDecimal postCoupLateFee;

    /**
     * 优惠提前结清手续费(前值)
     */
    private BigDecimal preCoupPreFee;

    /**
     * 优惠提前结清手续费(后值)
     */
    private BigDecimal postCoupPreFee;

    /**
     * 优惠本金调整值
     */
    private BigDecimal coupPrinAdjust;

    /**
     * 优惠利息调整值
     */
    private BigDecimal coupIntAdjust;

    /**
     * 优惠担保费调整值
     */
    private BigDecimal coupGuarFeeAdjust;

    /**
     * 优惠罚息调整值
     */
    private BigDecimal coupPenAdjust;

    /**
     * 优惠复利调整值
     */
    private BigDecimal coupCompAdjust;

    /**
     * 优惠违约金调整值
     */
    private BigDecimal coupLateFeeAdjust;

    /**
     * 优惠提前结清手续费调整值
     */
    private BigDecimal coupPreFeeAdjust;

    /**
     * 减免本金(前值)
     */
    private BigDecimal preWavPrin;

    /**
     * 减免本金(后值)
     */
    private BigDecimal postWavPrin;

    /**
     * 减免利息(前值)
     */
    private BigDecimal preWavInt;

    /**
     * 当前减免利息
     */
    private BigDecimal postWavInt;

    /**
     * 减免担保费(前值)
     */
    private BigDecimal preWavGuarFee;

    /**
     * 减免担保费(后值)
     */
    private BigDecimal postWavGuarFee;

    /**
     * 减免罚息(前值)
     */
    private BigDecimal preWavPen;

    /**
     * 当前减免罚息
     */
    private BigDecimal postWavPen;

    /**
     * 减免复利(前值)
     */
    private BigDecimal preWavComp;

    /**
     * 当前减免复利
     */
    private BigDecimal postWavComp;

    /**
     * 减免违约金(前值)
     */
    private BigDecimal preWavLateFee;

    /**
     * 当前减免滞纳金
     */
    private BigDecimal postWavLateFee;

    /**
     * 减免提前结清手续费(前值)
     */
    private BigDecimal preWavPreFee;

    /**
     * 减免提前结清手续费(后值)
     */
    private BigDecimal postWavPreFee;

    /**
     * 减免本金调整值
     */
    private BigDecimal wavPrinAdjust;

    /**
     * 减免利息调整值
     */
    private BigDecimal wavIntAdjust;

    /**
     * 减免担保费调整值
     */
    private BigDecimal wavGuarFeeAdjust;

    /**
     * 减免罚息调整值
     */
    private BigDecimal wavPenAdjust;

    /**
     * 减免复利调整值
     */
    private BigDecimal wavCompAdjust;

    /**
     * 减免违约金(调整值)
     */
    private BigDecimal wavLateFeeAdjust;

    /**
     * 减免提前结清手续费调整值
     */
    private BigDecimal wavPreFeeAdjust;

    /**
     * 当前本金调整金额(前值)
     */
    private BigDecimal preAdjPrin;

    /**
     * 当前本金调整金额
     */
    private BigDecimal postAdjPrin;

    /**
     * 调整本金调整值
     */
    private BigDecimal adjPrinAdjust;

    /**
     * 当前利息调整金额(前值)
     */
    private BigDecimal preAdjInt;

    /**
     * 当前利息调整金额
     */
    private BigDecimal postAdjInt;

    /**
     * 调整利息调整值
     */
    private BigDecimal adjIntAdjust;

    /**
     * 当前担保费调整金额(前值)
     */
    private BigDecimal preAdjGuarFee;

    /**
     * 当前担保费调整金额
     */
    private BigDecimal postAdjGuarFee;

    /**
     * 调整担保费调整值
     */
    private BigDecimal adjGuarFeeAdjust;

    /**
     * 当前罚息调整金额(前值)
     */
    private BigDecimal preAdjPen;

    /**
     * 当前罚息调整金额
     */
    private BigDecimal postAdjPen;

    /**
     * 调整罚息调整值
     */
    private BigDecimal adjPenAdjust;

    /**
     * 当前复利调整金额(前值)
     */
    private BigDecimal preAdjComp;

    /**
     * 当前复利调整金额(后值)
     */
    private BigDecimal postAdjComp;

    /**
     * 调整复利调整值
     */
    private BigDecimal adjCompAdjust;

    /**
     * 当前违约金调整金额(前值)
     */
    private BigDecimal preAdjLateFee;

    /**
     * 当前违约金调整金额(后值)
     */
    private BigDecimal postAdjLateFee;

    /**
     * 调整违约金调整值
     */
    private BigDecimal adjLateFeeAdjust;

    /**
     * 调整提前结清手续费(前值)
     */
    private BigDecimal preAdjPreFee;

    /**
     * 调整提前结清手续费(后值)
     */
    private BigDecimal postAdjPreFee;

    /**
     * 调整提前结清手续费调整值
     */
    private BigDecimal adjPreFeeAdjust;

    /**
     * 退货本金(前值)
     */
    private BigDecimal preRefundPrin;

    /**
     * 退货本金_后值
     */
    private BigDecimal postRefundPrin;

    /**
     * 退货本金调整值
     */
    private BigDecimal refundPrinAdjust;

    /**
     * 退货利息前值
     */
    private BigDecimal preRefundInt;

    /**
     * 退货利息后值
     */
    private BigDecimal postRefundInt;

    /**
     * 退货利息调整值
     */
    private BigDecimal refundIntAdjust;

    /**
     * 退货担保费前值
     */
    private BigDecimal preRefundGuarFee;

    /**
     * 退货担保费后值
     */
    private BigDecimal postRefundGuarFee;

    /**
     * 退货担保费调整值
     */
    private BigDecimal refundGuarFeeAdjust;

    /**
     * 退货罚息前值
     */
    private BigDecimal preRefundPen;

    /**
     * 退货罚息后值
     */
    private BigDecimal postRefundPen;

    /**
     * 退货罚息调整值
     */
    private BigDecimal refundPenAdjust;

    /**
     * 退货复利前值
     */
    private BigDecimal preRefundComp;

    /**
     * 退货复利后值
     */
    private BigDecimal postRefundComp;

    /**
     * 退货复利调整值
     */
    private BigDecimal refundCompAdjust;

    /**
     * 退货违约金前值
     */
    private BigDecimal preRefundLateFee;

    /**
     * 退货违约金后值
     */
    private BigDecimal postRefundLateFee;

    /**
     * 退货违约金调整值
     */
    private BigDecimal refundLateFeeAdjust;

    /**
     * 退货提前结清手续费前值
     */
    private BigDecimal preRefundPreFee;

    /**
     * 退货提前结清手续费后值
     */
    private BigDecimal postRefundPreFee;

    /**
     * 退货提前结清手续费调整值
     */
    private BigDecimal refundPreFeeAdjust;

    /**
     * 退货溢缴款前值
     */
    private BigDecimal preRefundDepBal;

    /**
     * 退货溢缴款后值
     */
    private BigDecimal postRefundDepBal;

    /**
     * 退货溢缴款调整值
     */
    private BigDecimal refundDepBalAdjust;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 最后更新时间
     */
    private Date updatedAt;

    /**
     * 乐观锁版本号
     */
    private Integer jpaVersion;

    /**
     * 应返总金额前值
     */
    private Integer preSchdTotalRebateAmt;

    /**
     * 应返总金额后值
     */
    private Integer postSchdTotalRebateAmt;

    /**
     * 应返总金额调整值
     */
    private Integer schdTotalRebateAmtAdj;

    /**
     * 已返总金额前值
     */
    private Integer preRebatedAmt;

    /**
     * 已返总金额后值
     */
    private Integer postRebatedAmt;

    /**
     * 已返总金额调整值
     */
    private Integer rebatedAmtAdj;

    /**
     * 应返本金前值
     */
    private Integer preSchdTotalRebatePrin;

    /**
     * 应返本金后值
     */
    private Integer postSchdTotalRebatePrin;

    /**
     * 应返本金调整值
     */
    private Integer schdTotalRebatePrinAdj;

    /**
     * 已返本金前值
     */
    private Integer preRebatedPrin;

    /**
     * 已返本金后值
     */
    private Integer postRebatedPrin;

    /**
     * 已返本金调整值
     */
    private Integer rebatedPrinAdj;

    /**
     * 应返利息前值
     */
    private Integer preSchdTotalRebateInt;

    /**
     * 应返利息后值
     */
    private Integer postSchdTotalRebateInt;

    /**
     * 应返利息调整值
     */
    private Integer schdTotalRebateIntAdj;

    /**
     * 已返利息前值
     */
    private Integer preRebatedInt;

    /**
     * 已返利息后值
     */
    private Integer postRebatedInt;

    /**
     * 已返利息调整值
     */
    private Integer rebatedIntAdj;

    /**
     * 应返担保费前值
     */
    private Integer preSchdTotalRebateGuarFee;

    /**
     * 应返担保费后值
     */
    private Integer postSchdTotalRebateGuarFee;

    /**
     * 应返担保费调整值
     */
    private Integer schdTotalRebateGuarFeeAdj;

    /**
     * 已返担保费前值
     */
    private Integer preRebatedGuarFee;

    /**
     * 已返担保费后值
     */
    private Integer postRebatedGuarFee;

    /**
     * 已返担保费调整值
     */
    private Integer rebatedGuarFeeAdj;

    /**
     * 应返提前结清手续费前值
     */
    private Integer preSchdTotalRebatePreFee;

    /**
     * 应返提前结清手续费后值
     */
    private Integer postSchdTotalRebatePreFee;

    /**
     * 应返提前结清手续费调整值
     */
    private Integer schdTotalRebatePreFeeAdj;

    /**
     * 已返提前结清手续费前值
     */
    private Integer preRebatedPreFee;

    /**
     * 已返提前结清手续费后值
     */
    private Integer postRebatedPreFee;

    /**
     * 已返提前结清手续费调整值
     */
    private Integer rebatedPreFeeAdj;

    /**
     * 初始应还资产管理咨询费(前值)
     */
    private BigDecimal preOrigSchdAmcFee;

    /**
     * 初始应还资产管理咨询费(后值)
     */
    private BigDecimal postOrigSchdAmcFee;

    /**
     * 初始应还资产管理咨询费调整值
     */
    private BigDecimal origSchdAmcFeeAdjust;

    /**
     * 原始应还总资产管理咨询费
     */
    private BigDecimal preSchdTotalAmcFee;

    /**
     * 当前应还总资产管理咨询费
     */
    private BigDecimal postSchdTotalAmcFee;

    /**
     * 应还资产管理咨询费调整值
     */
    private BigDecimal schdTotalAmcFeeAdjust;

    /**
     * 原始未还资产管理咨询费
     */
    private BigDecimal preUnpaidAmcFee;

    /**
     * 当前未还总资产管理咨询费
     */
    private BigDecimal postUnpaidAmcFee;

    /**
     * 未还资产管理咨询费调整值
     */
    private BigDecimal unpaidAmcFeeAdjust;

    /**
     * 已还资产管理咨询费(前值)
     */
    private BigDecimal prePaidAmcFee;

    /**
     * 当前已还资产管理咨询费
     */
    private BigDecimal postPaidAmcFee;

    /**
     * 已还资产管理咨询费调整值
     */
    private BigDecimal paidAmcFeeAdjust;

    /**
     * 当前资产管理咨询费调整金额(前值)
     */
    private BigDecimal preAdjAmcFee;

    /**
     * 当前资产管理咨询费调整金额
     */
    private BigDecimal postAdjAmcFee;

    /**
     * 调整资产管理咨询费调整值
     */
    private BigDecimal adjAmcFeeAdjust;

    /**
     * 原始优惠资产管理咨询费
     */
    private BigDecimal preCoupAmcFee;

    /**
     * 当前优惠资产管理咨询费
     */
    private BigDecimal postCoupAmcFee;

    /**
     * 优惠资产管理咨询费调整值
     */
    private BigDecimal coupAmcFeeAdjust;

    /**
     * 已返资产管理咨询费前值
     */
    private Integer preRebatedAmcFee;

    /**
     * 已返资产管理咨询费后值
     */
    private Integer postRebatedAmcFee;

    /**
     * 已返资产管理咨询费调整值
     */
    private Integer rebatedAmcFeeAdj;

    /**
     * 应返资产管理咨询费前值
     */
    private Integer preSchdTotalRebateAmcFee;

    /**
     * 应返资产管理咨询费后值
     */
    private Integer postSchdTotalRebateAmcFee;

    /**
     * 应返担资产管理咨询费调整值
     */
    private Integer schdTotalRebateAmcFeeAdj;
}
