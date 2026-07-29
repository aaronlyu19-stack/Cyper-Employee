package cn.caijiajia.accountingoperation.constant.tag;

import cn.caijiajia.accountingoperation.common.constants.IEnum;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @description: 标签组明细-枚举
 * @author: xiajiyun
 * @createDate: 2022-04-25 6:19 下午
 */
public enum TagTypeDetailEnum implements IEnum<String> {

    // 标签组明细类型：回购标签组-资产标，回购标签组-结算标
    BUYBACK_ASSETS("BUYBACK_ASSETS", "回购标签组-资产标"),
    BUYBACK_SETTLE("BUYBACK_SETTLE", "回购标签组-结算标"),
    ;

    TagTypeDetailEnum(String value, String desc) {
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

    private static Map<String, TagTypeDetailEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(TagTypeDetailEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    public static TagTypeDetailEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }



}
