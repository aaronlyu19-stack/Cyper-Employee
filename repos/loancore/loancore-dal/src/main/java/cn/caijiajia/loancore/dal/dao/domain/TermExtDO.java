package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TermAmountDefinition;
import cn.caijiajia.loancore.common.type.TermComponentType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 分期扩展信息
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class TermExtDO extends BaseDO {
    private String uid;
    private String billNo;
    private String termId;
    private Integer originRebateAmt;
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.ORIG_REBATE)
    private Integer originRebatePrin;
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.ORIG_REBATE)
    private Integer originRebateInt;
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.ORIG_REBATE)
    private Integer originRebateGuarFee;
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.ORIG_REBATE)
    private Integer originRebatePreFee;
    private Integer schdTotalRebateAmt;
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.SCHD_REBATE)
    private Integer schdTotalRebatePrin;
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.SCHD_REBATE)
    private Integer schdTotalRebateInt;
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.SCHD_REBATE)
    private Integer schdTotalRebateGuarFee;
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.SCHD_REBATE)
    private Integer schdTotalRebatePreFee;
    private Integer rebatedAmt;
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.REBATED)
    private Integer rebatedPrin;
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.REBATED)
    private Integer rebatedInt;
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.REBATED)
    private Integer rebatedGuarFee;
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.REBATED)
    private Integer rebatedPreFee;
    private Integer origSchdGuarFeeIn;
    private Integer origSchdGuarFeeOut;
    private Integer schdGuaranteeFeeIn;
    private Integer schdGuaranteeFeeOut;
    private Integer schdTotalGuarFeeIn;
    private Integer schdTotalGuarFeeOut;
    private Integer coupGuarFeeIn;
    private Integer coupGuarFeeOut;
    private Integer adjGuarFeeIn;
    private Integer adjGuarFeeOut;
    private Integer adjustChangeAmt;
    private Integer paidGuaranteeFeeIn;
    private Integer paidGuaranteeFeeOut;
    private Integer unpaidGuarFeeIn;
    private Integer unpaidGuarFeeOut;
    @TermAmountDefinition(componentType = TermComponentType.ACCTING, amountType = ComponentAmountType.ORIG)
    private Integer oriAcctingInt;
    @TermAmountDefinition(componentType = TermComponentType.UN_ACCTING, amountType = ComponentAmountType.ORIG)
    private Integer oriUnAcctingInt;
    @TermAmountDefinition(componentType = TermComponentType.ACCTING, amountType = ComponentAmountType.ADJUST)
    private Integer adjAcctingInt;
    @TermAmountDefinition(componentType = TermComponentType.UN_ACCTING, amountType = ComponentAmountType.ADJUST)
    private Integer adjUnAcctingInt;
    @TermAmountDefinition(componentType = TermComponentType.UN_ACCTING, amountType = ComponentAmountType.SCHD)
    private Integer unAcctingInt;
}
