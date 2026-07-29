package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EarlySettleInterestCalcType {
    FULL("全收", Indicator.N),
    ORDER_RATE("按订单按日计息", Indicator.Y),
    ACCOUNTING_AMT("按照计提金额计算", Indicator.Y),
    ;
    private String description;
    private Indicator useLendGuaranteeFeeCalcMethod;

}
