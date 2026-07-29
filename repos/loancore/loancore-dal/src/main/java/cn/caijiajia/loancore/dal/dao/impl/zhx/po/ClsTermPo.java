package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 对客借据期供信息表
 * Description: 对客借据期供信息表
 * Copyright: 数禾科技 Copyright(c) 2025-03-16
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_term")
public class ClsTermPo extends BasePo {
    /**
     * 借据期供编号
     */
    private String termId;
    /**
     * 机构编号
     */
    private String org;
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 借据编号
     */
    private String billNo;
    /**
     * 账期
     */
    private String stmtNo;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 子产品代码
     */
    private String productSubCd;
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
    private int origSchdPrin;
    /**
     * 放款原始利息
     */
    private int origSchdInt;
    /**
     * 放款原始担保费
     */
    private int origSchdGuarFee;
    /**
     * 原始罚息
     */
    private int origSchdPen;
    /**
     * 原始提前结清手续费
     */
    private int origSchdPreFee;
    /**
     * 放款原始总应收
     */
    private int origSchdAmt;
    /**
     * 应还本金
     */
    private int schdTotalPrin;
    /**
     * 应还利息
     */
    private int schdTotalInt;
    /**
     * 应还担保费
     */
    private int schdTotalGuarFee;
    /**
     * 应还罚息
     */
    private int schdTotalPen;
    /**
     * 应还提前结清手续费
     */
    private int schdTotalPreFee;
    /**
     * 应还总金额
     */
    private int schdTotalAmt;
    /**
     * 本金调整金额
     */
    private int adjPrin;
    /**
     * 利息调整金额
     */
    private int adjInt;
    /**
     * 担保费调整金额
     */
    private int adjGuarFee;
    /**
     * 罚息调整金额
     */
    private int adjPen;
    /**
     * 调整提前结清手续费
     */
    private int adjPreFee;
    /**
     * 调整总金额
     */
    private int adjAmt;
    /**
     * 优惠本金
     */
    private int coupPrin;
    /**
     * 优惠利息
     */
    private int coupInt;
    /**
     * 优惠担保费
     */
    private int coupGuarFee;
    /**
     * 优惠金额
     */
    private int coupAmt;
    /**
     * 已还本金
     */
    private int paidPrin;
    /**
     * 已还利息
     */
    private int paidInt;
    /**
     * 已还罚息
     */
    private int paidPen;
    /**
     * 已还担保费
     */
    private int paidGuaranteeFee;
    /**
     * 已还提前结清手续费
     */
    private int paidPreFee;
    /**
     * 已还金额
     */
    private int paidAmt;
    /**
     * 未还本金
     */
    private int unpaidPrin;
    /**
     * 未还利息
     */
    private int unpaidInt;
    /**
     * 未还担保费
     */
    private int unpaidGuarFee;
    /**
     * 未还罚息
     */
    private int unpaidPen;
    /**
     * 未还提前结清手续费
     */
    private int unpaidPreFee;
    /**
     * 未还总金额
     */
    private int unpaidAmt;
    /**
     * 结清时间
     */
    private Date paidOutTime;
    /**
     * 计提利息（应记利息 = 累计利息 + 已还利息）
     */
    private int acctingInt;
    /**
     * 计提罚息（应记罚息 = 累计罚息 + 已还罚息）
     */
    private int acctingPen;
    /**
     * 业务日期
     */
    private Date setupDate;
    /**
     * 还款方式
     */
    private String deductType;
    /**
     * 逾期阶段
     */
    private String overdueStage;
    /**
     * 历史最大逾期阶段
     */
    private String hstMaxOverdueStage;
    /**
     * 逾期天数
     */
    private Integer overdueDays;
    /**
     * 历史最大逾期天数
     */
    private int hstMaxOverdueDays;
    /**
     * 当期退货利息
     */
    private int refundInt;
    /**
     * 当期退货本金
     */
    private int refundPrin;
    /**
     * 当期退货担保费
     */
    private int refundGuarFee;
    /**
     * 退货溢缴款
     */
    private int returnDepositBal;
    /**
     * 是否出账
     */
    private String outAccount;
    /**
     * 出账日期
     */
    private Date outAccountAt;
    /**
     * 扣款中标识
     */
    private String deductFlag;
    /**
     * 是否代偿
     */
    private String compensated;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 资产编码
     */
    private String assetId;
    /**
     * 上次出息时间
     */
    private Date lastPenAt;
    /**
     * 结清类型
     */
    private String paidOutType;

    /**
     * 归属主体
     */
    private String ownedOrg;
}

