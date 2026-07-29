package cn.caijiajia.accountingoperation.common.constants.adjust;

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
public enum RequestTypeEnum implements IEnum<String> {

    //
    O("O", "o系统请求"),
    R("R", "从贷后阿瑞斯系统请求"),
    C("C", "客服系统请求"),
    RD("RD", "贷后阿瑞斯直连请求"),

    N("N", "协商还款请求")
    ;
    private final String value;

    /**
     * 请求场景描述
     */
    private final String desc;


    RequestTypeEnum(String value, String desc) {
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


    private static Map<String, RequestTypeEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(RequestTypeEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static RequestTypeEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }


}
