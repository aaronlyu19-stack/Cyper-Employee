package cn.caijiajia.fundcore.feign.loan.resp;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Created by wangzhiwei on 17/9/5.
 */
@RequiredArgsConstructor
@Getter
public enum CalculationMethodEnum {
    EQUAL_PRINCIPAL_AND_FEE("等额本息"),
    EQUAL_PRINCIPAL_AND_EQUAL_FEE("等本等息"),
    EQUAL_PRINCIPAL_AND_FEE_AND_WARRANTY_FEE("等额本息加保费"),
    EQUAL_PRINCIPAL_AND_FEE_BY_DAY("等额本息按日计息"),
    SYNC_WITH_BANK_AND_WARRANTY_FEE("资方回灌订单,差值保费补齐"),
    SYNC_WITH_BANK("资方回灌订单");

    private final String name;
}
