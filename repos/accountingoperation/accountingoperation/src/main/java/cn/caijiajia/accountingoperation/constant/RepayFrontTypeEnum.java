package cn.caijiajia.accountingoperation.constant;

import cn.caijiajia.accountingoperation.common.constants.IEnum;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @description: 校验repayfront场景-枚举
 * @author: xiajiyun
 * @createDate:
 */
public enum RepayFrontTypeEnum implements IEnum<String> {

    // 是否部分还款：Y-是，N-否
    OFFLINE_REPAY("offline_repay", "预约线下还款-还款阶段"),
    ADJUST("adjust", "预约线下还款-调账阶段"),
    ;
    private final String value;
    private final String desc;


    RepayFrontTypeEnum(String value, String desc) {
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


    private static Map<String, RepayFrontTypeEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(RepayFrontTypeEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static RepayFrontTypeEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }


}
