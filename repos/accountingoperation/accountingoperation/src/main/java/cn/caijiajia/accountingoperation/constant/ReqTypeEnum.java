package cn.caijiajia.accountingoperation.constant;

import cn.caijiajia.accountingoperation.common.constants.IEnum;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @description: 请求场景-枚举
 * @author: xiajiyun
 * @createDate:
 */
public enum ReqTypeEnum implements IEnum<String> {

    //
    MANUAL_DEDUCT("MANUAL_DEDUCT", "人工扣款"),
    ADJUST("ADJUST", "调账"),
    CHARGE_UP("CHARGE_UP", "挂帐列表"),
    REFUND("REFUND", "退款"),
    ;
    private final String value;

    /**
     * 请求场景描述
     */
    private final String desc;


    ReqTypeEnum(String value, String desc) {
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


    private static Map<String, ReqTypeEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(ReqTypeEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static ReqTypeEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }


}
