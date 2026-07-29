package cn.caijiajia.accountingoperation.constant;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.loan.common.constants.AccountAdjustBizEnum;
import cn.caijiajia.loan.common.constants.AccountAdjustOrderDirectionEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

@AllArgsConstructor
@Getter
public enum SubTxnCodeEnum {
    //担保费子成分
    WARRANTY_FEE_IN_UP("G557", "GUARANTEE_FEE", DirectionEnum.UP, SubComponentsEnum.WARRANTY_FEE_IN, "担保费-切点内子成分调增", AccountAdjustBizEnum.NORMAL),
    WARRANTY_FEE_IN_DOWN("G558", "GUARANTEE_FEE", DirectionEnum.DOWN, SubComponentsEnum.WARRANTY_FEE_IN, "担保费-切点内子成分调减", AccountAdjustBizEnum.NORMAL),

    WARRANTY_FEE_OUT_UP("G559", "GUARANTEE_FEE", DirectionEnum.UP, SubComponentsEnum.WARRANTY_FEE_OUT, "担保费-切点外子成分调增", AccountAdjustBizEnum.NORMAL),
    WARRANTY_FEE_OUT_DOWN("G560", "GUARANTEE_FEE", DirectionEnum.DOWN, SubComponentsEnum.WARRANTY_FEE_OUT, "担保费-切点外子成分调减", AccountAdjustBizEnum.NORMAL),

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
    private DirectionEnum direction;

    /**
     * 子成分
     */
    private SubComponentsEnum subComponentsEnum;

    /**
     * 说明
     */
    private String comment;

    private AccountAdjustBizEnum accountAdjustBizEnum;

    /**
     * 根据loan调整明细映射
     *
     * @param subComponentsEnum
     * @param direction
     * @return
     */
    public static SubTxnCodeEnum getSubTxnCode(SubComponentsEnum subComponentsEnum, DirectionEnum direction, AccountAdjustBizEnum bizEnum) {
        return Arrays.stream(SubTxnCodeEnum.values())
                .filter(txnCodeEnum -> txnCodeEnum.getSubComponentsEnum().equals(subComponentsEnum))
                .filter(txnCodeEnum -> txnCodeEnum.getDirection().equals(direction))
                .filter(txnCodeEnum -> txnCodeEnum.getAccountAdjustBizEnum().equals(bizEnum))
                .findFirst()
                .orElse(null);
    }

}
