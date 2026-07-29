package cn.caijiajia.loancore.dal.dao.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * SubTermFundDO
 * @description: SubTermFundDO
 * @author: zfl
 * @create: 2025-11-28 14:18
 **/
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SubTermFundDO extends BaseDO{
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
     * 原始罚息
     */
    private Integer origSchdPen;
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
     * 应还罚息
     */
    private Integer schdTotalPen;
    /**
     * 应还总金额
     */
    private Integer schdTotalAmt;
    /**
     * 本金调整金额
     */
    private Integer adjPrin;
    /**
     * 利息调整金额
     */
    private Integer adjInt;
    /**
     * 罚息调整金额
     */
    private Integer adjPen;
    /**
     * 调整总金额
     */
    private Integer adjAmt;
    /**
     * 实结本金
     */
    private Integer actualPrin;
    /**
     * 实结利息
     */
    private Integer actualInt;
    /**
     * 实结罚息
     */
    private Integer actualPen;
    /**
     * 实结金额
     */
    private Integer actualAmt;
    /**
     * 应结本金
     */
    private Integer schdActualPrin;
    /**
     * 应结利息
     */
    private Integer schdActualInt;
    /**
     * 应结罚息
     */
    private Integer schdActualPen;
    /**
     * 应结金额
     */
    private Integer schdActualAmt;
    /**
     * 未还本金
     */
    private Integer unpaidPrin;
    /**
     * 未还利息
     */
    private Integer unpaidInt;
    /**
     * 未还罚息
     */
    private Integer unpaidPen;
    /**
     * 未还总金额
     */
    private Integer unpaidAmt;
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
    private String fund;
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
}
