package cn.caijiajia.accountingoperation.constant;

import cn.caijiajia.loan.common.constants.AccountAdjustBizEnum;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@AllArgsConstructor
@Getter
public enum TxnCodeEnum {

    // 本金
    PRINCIPAL_UP("G205", "PRINCIPAL", AccountAdjustOrderDirectionEnum.UP, ComponentsEnum.PRINCIPAL, "本金借调", AccountAdjustBizEnum.NORMAL),
    PRINCIPAL_DOWN("G206", "PRINCIPAL", AccountAdjustOrderDirectionEnum.DOWN, ComponentsEnum.PRINCIPAL, "本金贷调", AccountAdjustBizEnum.NORMAL),
    // 利息
    FEE_UP("G207", "INTEREST", AccountAdjustOrderDirectionEnum.UP, ComponentsEnum.FEE, "利息借调", AccountAdjustBizEnum.NORMAL),
    FEE_DOWN("G208", "INTEREST", AccountAdjustOrderDirectionEnum.DOWN, ComponentsEnum.FEE, "利息贷调", AccountAdjustBizEnum.NORMAL),
    // 罚息
    INTEREST_UP("G227", "PENALTY", AccountAdjustOrderDirectionEnum.UP, ComponentsEnum.INTEREST, "罚息借调", AccountAdjustBizEnum.NORMAL),
    INTEREST_DOWN("G228", "PENALTY", AccountAdjustOrderDirectionEnum.DOWN, ComponentsEnum.INTEREST, "罚息贷调", AccountAdjustBizEnum.NORMAL),
    // 滞纳金
    LATE_FEE_UP("G317", "LATE_FEE", AccountAdjustOrderDirectionEnum.UP, ComponentsEnum.LATE_FEE, "滞纳金借调", AccountAdjustBizEnum.NORMAL),
    LATE_FEE_DOWN("G318", "LATE_FEE", AccountAdjustOrderDirectionEnum.DOWN, ComponentsEnum.LATE_FEE, "滞纳金贷调", AccountAdjustBizEnum.NORMAL),
    // 担保费
    WARRANTY_FEE_UP("G547", "GUARANTEE_FEE", AccountAdjustOrderDirectionEnum.UP, ComponentsEnum.WARRANTY_FEE, "担保费借调", AccountAdjustBizEnum.NORMAL),
    WARRANTY_FEE_DOWN("G548", "GUARANTEE_FEE", AccountAdjustOrderDirectionEnum.DOWN, ComponentsEnum.WARRANTY_FEE, "担保费贷调", AccountAdjustBizEnum.NORMAL),
    // 提前结清手续费
    EARLY_SETTLE_FEE_UP("G539", "ADV_SETTLE_FEE", AccountAdjustOrderDirectionEnum.UP, ComponentsEnum.EARLY_SETTLE_FEE, "提前结清手续费借调", AccountAdjustBizEnum.NORMAL),
    EARLY_SETTLE_FEE_DOWN("G540", "ADV_SETTLE_FEE", AccountAdjustOrderDirectionEnum.DOWN, ComponentsEnum.EARLY_SETTLE_FEE, "提前结清手续费贷调", AccountAdjustBizEnum.NORMAL),
    // 资产咨询顾问服务费
    AMC_FEE_UP("G561", "AMC_FEE", AccountAdjustOrderDirectionEnum.UP, ComponentsEnum.AMC_FEE, "资产咨询顾问服务费借调", AccountAdjustBizEnum.NORMAL),
    AMC_FEE_DOWN("G562", "AMC_FEE", AccountAdjustOrderDirectionEnum.DOWN, ComponentsEnum.AMC_FEE, "资产咨询顾问服务费贷调", AccountAdjustBizEnum.NORMAL),

    //返现本金
    REBATE_PRINCIPAL_UP("G549", "PRINCIPAL", AccountAdjustOrderDirectionEnum.UP, ComponentsEnum.PRINCIPAL, "返现本金借调",AccountAdjustBizEnum.REBATE),
    REBATE_PRINCIPAL_DOWN("G550", "PRINCIPAL", AccountAdjustOrderDirectionEnum.DOWN, ComponentsEnum.PRINCIPAL, "返现本金贷调",AccountAdjustBizEnum.REBATE),
    //返现利息
    REBATE_FEE_UP("G551", "INTEREST", AccountAdjustOrderDirectionEnum.UP, ComponentsEnum.FEE, "返现利息借调",AccountAdjustBizEnum.REBATE),
    REBATE_FEE_DOWN("G552", "INTEREST", AccountAdjustOrderDirectionEnum.DOWN, ComponentsEnum.FEE, "返现利息贷调",AccountAdjustBizEnum.REBATE),
    //返现担保费
    REBATE_WARRANTY_FEE_UP("G553", "GUARANTEE_FEE", AccountAdjustOrderDirectionEnum.UP, ComponentsEnum.WARRANTY_FEE, "返现担保费借调",AccountAdjustBizEnum.REBATE),
    REBATE_WARRANTY_FEE_DOWN("G554", "GUARANTEE_FEE", AccountAdjustOrderDirectionEnum.DOWN, ComponentsEnum.WARRANTY_FEE, "返现担保费贷调",AccountAdjustBizEnum.REBATE),
    //返现资产咨询顾问服务费
    REBATE_AMC_FEE_UP("G563", "AMC_FEE", AccountAdjustOrderDirectionEnum.UP, ComponentsEnum.AMC_FEE, "返现资产咨询顾问服务费借调",AccountAdjustBizEnum.REBATE),
    REBATE_AMC_FEE_DOWN("G564", "AMC_FEE", AccountAdjustOrderDirectionEnum.DOWN, ComponentsEnum.AMC_FEE, "返现资产咨询顾问服务费贷调",AccountAdjustBizEnum.REBATE),

    ;
    /**
     * loancore交易码
     */
    private String txnCode;
    /**
     * loancore余额成分
     */
    private String bnpType;
    /**
     * loan调整方向
     */
    private AccountAdjustOrderDirectionEnum direction;

    /**
     * loan调整成分
     */
    private ComponentsEnum componentsEnum;

    /**
     * 说明
     */
    private String comment;

    private AccountAdjustBizEnum accountAdjustBizEnum;

    /**
     * 根据loan调整明细映射
     *
     * @param componentsEnum
     * @param direction
     * @return
     */
    public static TxnCodeEnum getTxnCode(ComponentsEnum componentsEnum, AccountAdjustOrderDirectionEnum direction, AccountAdjustBizEnum bizEnum) {
        return Arrays.stream(TxnCodeEnum.values())
                .filter(txnCodeEnum -> txnCodeEnum.getComponentsEnum().equals(componentsEnum))
                .filter(txnCodeEnum -> txnCodeEnum.getDirection().equals(direction))
                .filter(txnCodeEnum -> txnCodeEnum.getAccountAdjustBizEnum().equals(bizEnum))
                .findFirst()
                .orElse(null);
    }
}

