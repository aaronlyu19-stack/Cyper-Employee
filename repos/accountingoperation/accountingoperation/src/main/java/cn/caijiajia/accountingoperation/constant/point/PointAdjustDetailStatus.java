package cn.caijiajia.accountingoperation.constant.point;

import cn.caijiajia.accountingoperation.common.constants.IEnum;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


public enum PointAdjustDetailStatus implements IEnum<String> {

    // 状态：INIT-初始化,PROCESS-处理中,SUCCESS-成功,FAIL-失败
    INIT("INIT", "初始化"),
    PROCESS("PROCESS", "处理中"),
    SUCCESS("SUCCESS", "成功"),
    FAIL("FAIL", "失败"),
    ;
    private final String value;

    /**
     * 请求场景描述
     */
    private final String desc;


    PointAdjustDetailStatus(String value, String desc) {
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


    private static Map<String, PointAdjustDetailStatus> mappings = new HashMap<>();

    static {
        Arrays.stream(PointAdjustDetailStatus.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static PointAdjustDetailStatus resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }


}
