package cn.caijiajia.accountingoperation.constant.adjust;

import cn.caijiajia.accountingoperation.common.constants.IEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 调账来源-枚举
 * @author: xiajiyun
 */
public enum AdjustSourceEnum implements IEnum<String> {

    // 调账来源，ADJUST_WORK-账务调整工单，OFFINE_REAPY-预约线下还款调账，AUTO_UP-系统自动调增
    ADJUST_WORK("ADJUST_WORK", "账务调整工单"),
    OFFINE_REAPY("OFFINE_REAPY", "预约线下还款调账"),
    AUTO_UP("AUTO_UP", "系统自动调增"),
    NEGOTIATE_REPAY("NEGOTIATE_REPAY", "协商还款自动调减"),

    ;
    private final String value;
    private final String desc;


    AdjustSourceEnum(String value, String desc) {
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


    private static Map<String, AdjustSourceEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(AdjustSourceEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static AdjustSourceEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }


}
