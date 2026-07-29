package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <pre>
 * 资金期供对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class TermFundDO extends BaseDO {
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
    private LocalDate pmtDueDate;
    /**
     * 宽限日
     */
    private LocalDate graceDate;
    /**
     * 期供状态
     */
    private TermStatus termStatus;
    /**
     * 放款原始本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.ORIG)
    private Integer origSchdPrin;
    /**
     * 放款原始利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.ORIG)
    private Integer origSchdInt;
    /**
     * 原始罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.ORIG)
    private Integer origSchdPen;
    /**
     * 放款原始总应收
     */
    private Integer origSchdAmt;
    /**
     * 应还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalPrin;
    /**
     * 应还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalInt;
    /**
     * 应还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.SCHD)
    private Integer schdTotalPen;
    /**
     * 应还总金额
     */
    private Integer schdTotalAmt;
    /**
     * 本金调整金额
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.ADJUST)
    private Integer adjPrin;
    /**
     * 利息调整金额
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.ADJUST)
    private Integer adjInt;
    /**
     * 罚息调整金额
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.ADJUST)
    private Integer adjPen;
    /**
     * 调整总金额
     */
    private Integer adjAmt;
    /**
     * 实还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.PAID)
    private Integer paidPrin;
    /**
     * 实还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.PAID)
    private Integer paidInt;
    /**
     * 实还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.PAID)
    private Integer paidPen;
    /**
     * 实还金额
     */
    private Integer paidAmt;
    /**
     * 应结本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.SCHD_ACL)
    private Integer schdActualPrin;
    /**
     * 应结利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.SCHD_ACL)
    private Integer schdActualInt;
    /**
     * 应结罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.SCHD_ACL)
    private Integer schdActualPen;
    /**
     * 应结金额
     */
    private Integer schdActualAmt;
    /**
     * 未还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidPrin;
    /**
     * 未还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidInt;
    /**
     * 未还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.UNPAID)
    private Integer unpaidPen;
    /**
     * 未还总金额
     */
    private Integer unpaidAmt;
    /**
     * 结清时间
     */
    private LocalDateTime paidOutTime;
    /**
     * 扣款中标识
     */
    private Indicator payFlag;
    /**
     * 是否代偿
     */
    private String compensated;
    /**
     * 资金方
     */
    private String fund;
    /**
     * 资产编码
     */
    private String assetId;
    /**
     * 应打标，应代偿应分润
     */
    private ActualLabelEnum dueLabel;
    /**
     * 实打标，实代偿实分润
     */
    private ActualLabelEnum actualLabel;
    /**
     * 逾期状态
     */
    private String overdueStage = OverDueStage.M0.name();
    /**
     * 结清类型
     */
    private PaidOutType paidOutType;
    /**
     * 债转标记
     */
    private String debtTransferLabel;
    /**
     * 债转时间
     */
    private LocalDate debtTransferDate;
    /**
     * 应结清时间
     */
    private LocalDateTime duePaidOutTime;

}
