package cn.caijiajia.repayengine.service.test.constants;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/7/23
 */
public enum ConfplusTypeEnum {

    INTEGER("int"),
    DOUBLE("double"),
    LONG("long"),
    JSON("json"),
    ARRAY("array"),
    STRING("str"),
    ;

    private static final Map<String, ConfplusTypeEnum> reverseMap = Arrays.stream(ConfplusTypeEnum.values()).collect(Collectors.toMap(ConfplusTypeEnum::getExt, item -> item));


    @Getter
    private final String ext;

    ConfplusTypeEnum(String ext) {
        this.ext = ext;
    }

    public static ConfplusTypeEnum calcFromExt(String extInput) {
        return Objects.requireNonNull(reverseMap.get(extInput), extInput + "无法识别");
    }

    public static Object parse(String value, ConfplusTypeEnum type) {
        switch (type) {
            case JSON:
                return com.alibaba.fastjson.JSON.parse(value).toString();
            case ARRAY:
                return com.alibaba.fastjson.JSON.parseArray(value).toString();
            case STRING:
                return value;
            case LONG:
            case DOUBLE:
            case INTEGER:
                return Integer.valueOf(value);
            default:
                throw new RuntimeException("无法识别的类型：" + type + " : " + value);
        }
    }

    public static ConfplusTypeEnum calcFromBaseType(Object obj) {
        if (obj instanceof String) {
            if (StringUtils.startsWith((String) obj, "{")) {
                return JSON;
            } else if (StringUtils.startsWith((String) obj, "[")) {
                return ARRAY;
            }
            return STRING;
        } else if (obj instanceof Integer) {
            return INTEGER;
        } else if (obj instanceof Double) {
            return DOUBLE;
        } else if (obj instanceof Long) {
            return LONG;
        } else {
            throw new RuntimeException("无法识别的类型：" + obj.getClass());
        }
    }
}
