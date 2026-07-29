package cn.caijiajia.accountingoperation.common.constants.tag;

import cn.caijiajia.accountingoperation.common.constants.IEnum;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


/**
 * 打标请求类型枚举
 */
public enum TagRequestTypeEnum implements IEnum<String> {
    WORKER_ORDER("WORKER_ORDER", "工单打标"),
    INTERFACE_SYNC("INTERFACE_SYNC", "接口同步打标"),
    INTERFACE_ASYNC("INTERFACE_ASYNC", "接口异步打标"),
    ;

    TagRequestTypeEnum(String value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    private final String value;
    private final String desc;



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


    /**
     * 判断是否匹配
     * @param value value
     * @return boolean
     */
    @Override
    public boolean matches(String value) {
        if (null == value) {
            return false;
        }
        return Objects.equals(value, getValue());
    }

    /**
     * 判断是否匹配
     * @param valueBean
     * @return boolean
     */
    @Override
    public boolean matches(IEnum<String> valueBean) {
        if (null == valueBean) {
            return false;
        }
        return matches(valueBean.getValue());
    }

    private static Map<String, TagRequestTypeEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(TagRequestTypeEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    /**
     * 根据accountBusinessCode获取枚举
     * @param accountBusinessCode  accountBusinessCode
     * @return TagRequestTypeEnum
     */
    public static TagRequestTypeEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }

}
