package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 对资借据期供信息表
 * Description: 对资借据期供信息表
 * Copyright: 数禾科技 Copyright(c) 2025-03-16
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_term_fund")
public class ClsTermFundPo extends BasePo {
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
     * 原始罚息
     */
    private int origSchdPen;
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
     * 应还罚息
     */
    private int schdTotalPen;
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
     * 罚息调整金额
     */
    private int adjPen;
    /**
     * 调整总金额
     */
    private int adjAmt;
    /**
     * 实结本金
     */
    private int actualPrin;
    /**
     * 实结利息
     */
    private int actualInt;
    /**
     * 实结罚息
     */
    private int actualPen;
    /**
     * 实结金额
     */
    private int actualAmt;
    /**
     * 应结本金
     */
    private int schdActualPrin;
    /**
     * 应结利息
     */
    private int schdActualInt;
    /**
     * 应结罚息
     */
    private int schdActualPen;
    /**
     * 应结金额
     */
    private int schdActualAmt;
    /**
     * 未还本金
     */
    private int unpaidPrin;
    /**
     * 未还利息
     */
    private int unpaidInt;
    /**
     * 未还罚息
     */
    private int unpaidPen;
    /**
     * 未还总金额
     */
    private int unpaidAmt;
    /**
     * 结清时间
     */
    private Date paidOutTime;
    /**
     * 扣款中标识
     */
    private String deductFlag;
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
     * 应打标，应代偿应分润
     */
    private String dueLabel;
    /**
     * 实打标，实代偿实分润
     */
    private String actualLabel;
    /**
     * 结清类型
     */
    private String paidOutType;
    /**
     * 债转标记
     */
    private String debtTransferLabel;
    /**
     * 债转时间
     */
    private Date debtTransferDate;
    /**
     * 应结清时间
     */
    private Date duePaidOutTime;
}
