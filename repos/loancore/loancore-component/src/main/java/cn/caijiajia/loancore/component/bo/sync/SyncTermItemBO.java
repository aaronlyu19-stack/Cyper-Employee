package cn.caijiajia.loancore.component.bo.sync;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TermAmountDefinition;
import cn.caijiajia.loancore.common.type.TermComponentType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


/**
 * 分期计划同步调整BO
 */
@Getter
@Setter
@ToString
public class SyncTermItemBO  {

    /**
     * 分期期数
     */
    private Integer termNo;
    /**
     * 应还本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.SCHD)
    private Integer principal;
    /**
     * 应还利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.SCHD)
    private Integer interest;
    /**
     * 应还保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.SCHD)
    private Integer guaranteeFee;
    /**
     * 应还罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.SCHD)
    private Integer pen;
    /**
     * 应还提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.SCHD)
    private Integer preFee;
}
