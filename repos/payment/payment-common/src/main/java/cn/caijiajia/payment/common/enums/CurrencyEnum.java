package cn.caijiajia.payment.common.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * [{
 * "code": "CNY",
 * "message": "人民币"
 * }, {
 * "code": "HKD",
 * "message": "港币"
 * }, {
 * "code": "USD",
 * "message": "美元"
 * }]
 */
@Getter
public enum CurrencyEnum {
    CNY("CNY", "人民币"),
    HKD("HKD", "港币"),
    USD("USD", "美元"),
    ;

    private String code;
    private String desc;

    CurrencyEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static CurrencyEnum getCurrencyEnumByDesc(String desc) {
        if (StringUtils.isBlank(desc)) {
            return null;
        }
        for (CurrencyEnum currencyEnum : CurrencyEnum.values()) {
            if (desc.contains(currencyEnum.getDesc())) {
                return currencyEnum;
            }
        }
        return null;
    }
}
