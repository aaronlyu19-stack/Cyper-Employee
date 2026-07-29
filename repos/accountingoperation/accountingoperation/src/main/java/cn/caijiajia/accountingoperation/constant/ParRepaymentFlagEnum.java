package cn.caijiajia.accountingoperation.constant;

import cn.caijiajia.accountingoperation.common.constants.IEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 部分还款-枚举
 * @author: xiajiyun
 * @createDate:
 */
public enum ParRepaymentFlagEnum implements IEnum<String> {

    // 是否部分还款：Y-是，N-否
    Y("Y", "是"),
    N("N", "否"),
    ;
    private final String value;
    private final String desc;


    ParRepaymentFlagEnum(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }


    @Override
    public String toString() {
        return super.toString();
    }

    @Override
    public String getDesc() {
        return desc;
    }

    @Override
    public String getValue() {
        return value;
    }


    @Override
    public boolean matches(String value) {
        if (null == value) {
            return false;
        }
        return Objects.equals(value, getValue());
    }

    @Override
    public boolean matches(IEnum<String> valueBean) {
        if (null == valueBean) {
            return false;
        }
        return matches(valueBean.getValue());
    }


    private static Map<String, ParRepaymentFlagEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(ParRepaymentFlagEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static ParRepaymentFlagEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }


}
