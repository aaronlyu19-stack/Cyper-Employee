package cn.caijiajia.accountingoperation.common.constants.chargeup;

import cn.caijiajia.accountingoperation.common.constants.IEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


/**
 * 请求场景-枚举
 */
@Getter
@AllArgsConstructor
public enum ChargeUpRequestSceneEnum implements IEnum<String> {

    ONLINE_ROBOT("C", "客服系统机器人请求"),
    OPERATION_SYSTEM("C", "运营系统"),
    ;
    private final String source;

    /**
     * 请求场景描述
     */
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
        return source;
    }

    /**
     * 匹配枚举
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
     * 匹配枚举
     * @param valueBean valueBean
     * @return boolean
     */
    @Override
    public boolean matches(IEnum<String> valueBean) {
        if (null == valueBean) {
            return false;
        }
        return matches(valueBean.getValue());
    }


    private static Map<String, ChargeUpRequestSceneEnum> mappings = new HashMap<>();

    static {
        Arrays.stream(ChargeUpRequestSceneEnum.values())
                .forEach(demoEnum -> mappings.put(demoEnum.getValue(), demoEnum));

    }

    /**
     * 根据value获取枚举
     * @param accountBusinessCode accountBusinessCode
     * @return ChargeUpRequestSceneEnum
     */
    public static ChargeUpRequestSceneEnum resolve(String accountBusinessCode) {
        return mappings.get(accountBusinessCode);
    }


}
