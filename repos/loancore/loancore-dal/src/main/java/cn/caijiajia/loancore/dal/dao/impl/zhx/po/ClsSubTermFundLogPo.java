package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 对资分期日志表
 * Description: 对资分期日志表
 * Copyright: 数禾科技 Copyright(c) 2025-03-21
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_sub_term_fund_log")
public class ClsSubTermFundLogPo extends BasePo {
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
    private String adjustType;
    /**
     * 借据编号
     */
    private String subBillNo;
    /**
     * 原始期供状态
     */
    private String preTermStatus;
    /**
     * 当前期供状态
     */
    private String postTermStatus;
    /**
     * 原始期供出账状态
     */
    private String preTermOutAccount;
    /**
     * 当前期供出账状态
     */
    private String postTermOutAccount;
    /**
     * 原始期供代偿状态
     */
    private String preTermCompensatory;
    /**
     * 当前期供代偿状态
     */
    private String postTermCompensatory;
    /**
     * 还款场景
     */
    private String repayScene;
    /**
     * 到期还款日
     */
    private Date pmtDueDate;
    /**
     * 宽限日
     */
    private Date graceDate;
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
     * 实结本金(前值)
     */
    private Integer preActualPrin;
    /**
     * 当前实结本金
     */
    private Integer postActualPrin;
    /**
     * 实结本金调整值
     */
    private Integer actualPrinAdjust;
    /**
     * 实结利息(前值)
     */
    private Integer preActualInt;
    /**
     * 当前实结利息
     */
    private Integer postActualInt;
    /**
     * 实结利息调整值
     */
    private Integer actualIntAdjust;
    /**
     * 实结罚息(前值)
     */
    private Integer preActualPen;
    /**
     * 当前实结罚息
     */
    private Integer postActualPen;
    /**
     * 实结罚息调整值
     */
    private Integer actualPenAdjust;
    /**
     * 应结本金(前值)
     */
    private Integer preSchdActualPrin;
    /**
     * 当前应结本金
     */
    private Integer postSchdActualPrin;
    /**
     * 应结本金调整值
     */
    private Integer schdActualPrinAdjust;
    /**
     * 应结利息(前值)
     */
    private Integer preSchdActualInt;
    /**
     * 当前应结利息
     */
    private Integer postSchdActualInt;
    /**
     * 应结利息调整值
     */
    private Integer schdActualIntAdjust;
    /**
     * 应结罚息(前值)
     */
    private Integer preSchdActualPen;
    /**
     * 当前应结罚息
     */
    private Integer postSchdActualPen;
    /**
     * 应结罚息调整值
     */
    private Integer schdActualPenAdjust;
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
     * 分期还款金额
     */
    private Integer termRepayAmt;
    /**
     * 交易时间
     */
    private Date transTime;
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
     * 版本号
     */
    private Integer bizVersion;
    /**
     * 业务主键全局唯一
     */
    private String logId;
}
