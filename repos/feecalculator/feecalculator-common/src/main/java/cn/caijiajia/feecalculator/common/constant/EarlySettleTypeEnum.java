package cn.caijiajia.feecalculator.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EarlySettleTypeEnum {

    PRINCIPAL_AND_FEE_EARLY_SETTLE(true,"本息提前结清"),
    ALL_EARLY_SETTLE(true,"全部提前结清"),
    PRINCIPAL_AND_FEE_AND_WARRANTY_IN_SETTLE(true,"本息及切点内子保费结清"),
    NOT_EARLY_SETTLE(false,"非提前结清");

    private boolean isEarlySettle;

    private String desc;


}
