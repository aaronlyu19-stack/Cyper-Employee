package cn.caijiajia.fundcore.bo.clearing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author MJC
 * @create 2021/7/12
 * @desc 二清还款各成分（除金额）
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class RepayPlanItemBo {

    /**
     * 主键ID
     */
    private Long repayPlanId;
    /**
     * stageOrderId
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 资金方借据号
     */
    private String loanReceiptNo;

    /**
     * 还款计划号
     */
    private String stagePlanNo;

    /**
     * 资金方
     */
    private String fund;

    /**
     * 资方ID
     */
    private String assetId;

    /**
     * 期数
     */
    private Integer stageNo;

    /**
     * 总期数
     */
    private Integer totalStage;

    /**
     * 约定还款日
     */
    private Date agreedRepayDate;

    /**
     * 宽限天数
     */
    private Integer graceDays;

    /**
     * 最晚还款日
     */
    private Date latestRepayDate;

    /**
     * 还呗还款状态
     */
    private Byte hbStatus;

    /**
     * 资方还款状态
     */
    private Byte fundStatus;

    /**
     * 还呗还款时间
     */
    private Date hbRepaidTime;

    /**
     * 资方还款时间
     */
    private Date fundRepaidTime;

    /**
     * 提前结清 1 是 0 否
     */
    private Boolean aheadStatus;

    /**
     * 还款方式 OFFLINE ONLINE
     */
    private String repayMode;


    /**
     * 最后一次记罚息日期
     */
    private String lastPenaltyDate;

    /**
     * 最后一次记利息日期
     */
    private String lastInterestDate;

    /**
     * 最后一次实结日期
     */
    private String lastActualRepaidDate;

    /**
     * 对账状态
     */
    private String reconState;

    /**
     * 应打标 compensatory "应代偿" buyback "应回购" claim "应理赔"
     */
    private String dueLabel;

    /**
     * 实打标 compensatory "应代偿" buyback "应回购" claim "应理赔"
     */
    private String actualLabel;

    /**
     * 更新版本号
     */
    private Integer version;

    /**
     * 原始应还本金
     */
    private Integer origDuePrincipal;

    /**
     * 原始应还本金利息
     */
    private Integer origDueInterest;

    /**
     * 原始应还保费
     */
    private Integer origDueCharge;

    /**
     * 原始应还手续费
     */
    private Integer origDueFee;

    /**
     * 原始应还AMC资产管理费
     */
    private Integer origDueAmcServiceFee;

    /**
     * 原始应还总金额
     */
    private Integer origDueTotalAmount;

    /**
     * 优惠本金
     */
    private Integer freePrincipal;

    /**
     * 优惠利息
     */
    private Integer freeInterest;

    /**
     * 优惠保费
     */
    private Integer freeCharge;

    /**
     * 优惠手续费
     */
    private Integer freeFee;

    /**
     * 优惠总金额
     */
    private Integer freeTotalAmount;

    /**
     * 应还本金
     */
    private Integer duePrincipal;

    /**
     * 应还利息
     */
    private Integer dueInterest;

    /**
     * 应还保费
     */
    private Integer dueCharge;

    /**
     * 应还罚息
     */
    private Integer duePenalty;

    /**
     * 应还违约金（逾期）
     */
    private Integer dueBreachOverdue;

    /**
     * 应还违约金（提前结清）
     */
    private Integer dueBreachEarlySettle;

    /**
     * 应还手续费
     */
    private Integer dueFee;

    /**
     * 应还AMC资产管理费用
     */
    private Integer dueAmcServiceFee;

    /**
     * 应还减免金额
     */
    private Integer dueReduAmount;

    /**
     * 应还总金额
     */
    private Integer dueTotalAmount;

    /**
     * 已还（应结）本金
     */
    private Integer repaidPrincipal;

    /**
     * 已还（应结）利息
     */
    private Integer repaidInterest;

    /**
     * 已还（应结）保费
     */
    private Integer repaidCharge;

    /**
     * 已还（应结）罚息
     */
    private Integer repaidPenalty;

    /**
     * 已还（应结）违约金（逾期）
     */
    private Integer repaidBreachOverdue;

    /**
     * 已还（应结）违约金（提前结清）
     */
    private Integer repaidBreachEarlySettle;

    /**
     * 已还（应结）手续费
     */
    private Integer repaidFee;

    /**
     * 已还（应结）AMC资产管理费
     */
    private Integer repaidAmcServiceFee;

    /**
     * 已还（应结）总金额
     */
    private Integer repaidTotalAmount;

    /**
     * 未还（剩余）本金
     */
    private Integer unpaidPrincipal;

    /**
     * 未还（剩余）利息
     */
    private Integer unpaidInterest;

    /**
     * 未还（剩余）保费
     */
    private Integer unpaidCharge;

    /**
     * 未还（剩余）罚息
     */
    private Integer unpaidPenalty;

    /**
     * 未还（剩余）违约金（逾期）
     */
    private Integer unpaidBreachOverdue;

    /**
     * 未还（剩余）违约金（提前结清）
     */
    private Integer unpaidBreachEarlySettle;

    /**
     * 未还（剩余）手续费
     */
    private Integer unpaidFee;

    /**
     * 未还（剩余）AMC资产管理费
     */
    private Integer unpaidAmcServiceFee;

    /**
     * 未还减免金额
     */
    private Integer unpaidReduAmount;

    /**
     * 未还（剩余）总金额
     */
    private Integer unpaidTotalAmount;

    /**
     * 实结本金
     */
    private Integer actualRepaidPrincipal;

    /**
     * 实结利息
     */
    private Integer actualRepaidInterest;

    /**
     * 实结保费
     */
    private Integer actualRepaidCharge;

    /**
     * 实结罚息
     */
    private Integer actualRepaidPenalty;

    /**
     * 实结违约金（逾期）
     */
    private Integer actualRepaidBreachOverdue;

    /**
     * 实结违约金（提前结清）
     */
    private Integer actualRepaidBreachEarlySettle;

    /**
     * 实结手续费
     */
    private Integer actualRepaidFee;

    /**
     * 实结AMC资产管理费
     */
    private Integer actualRepaidAmcServiceFee;

    /**
     * 实结总金额
     */
    private Integer actualRepaidTotalAmount;

    /**
     * 最后对账日期
     */
    private String lastReconDate;

    /**
     * 应结算日期
     */
    private String repaidDate;

    /**
     * 扩展字段
     */
    private String extraComponent;

    /**
     * 担保模式 INDEPENDENT(独立担保) UNION(联合担保) UNSECURED（无担保）
     */
    private String guaranteeModel;

    /**
     * 针对提前还款的订单记录应推送的日期
     */
    private String duePushDate;

    /**
     * 债转标
     */
    private String debtTransferLabel;

    /**
     * 债转时间
     */
    private Date debtTransferDate;
}
