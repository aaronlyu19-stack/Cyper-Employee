package cn.caijiajia.accountingoperation.common.constants.adjust;

import cn.caijiajia.accountingoperation.common.constants.IEnum;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @description: 调整产品-枚举
 * @author: xiajiyun
 * @createDate:
 */
public enum AjustOrderTypeEnum implements IEnum<String> {

    //
    ORDER("ORDER", "订单制"),
    STMT("STMT", "账单制"),
    ALL("ALL", "全部"),
    ;
    private final String value;

    /**
     * 描述
     */
    private final String desc;


    AjustOrderTypeEnum(String value, String desc) {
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


    private static Map<String, AjustOrderTypeEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(AjustOrderTypeEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static AjustOrderTypeEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }


}
