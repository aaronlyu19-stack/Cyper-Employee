package cn.caijiajia.channelcore.openapi.crypt.dxm;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;

/**
 * JsonUtil
 *
 * @author gaoteng
 */
public class Json {

    private static final JsonMapper MAPPER = new JsonMapper();

    static {
        // 关闭日期以时间戳表示
        MAPPER.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        // 反序列化时遇到不认识的属性也不会抛错
        MAPPER.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        MAPPER.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);

        // 只有标注有@JsonView注解的属性才会被序列化进视图里，没有此注解的属性将被忽略
        MAPPER.disable(MapperFeature.DEFAULT_VIEW_INCLUSION);
        // get方法必须有匹配的set方法才算属性
        MAPPER.enable(MapperFeature.REQUIRE_SETTERS_FOR_GETTERS);
        // getURL -> URL
        MAPPER.enable(MapperFeature.USE_STD_BEAN_NAMING);

        // 不输出null值对应的属性, 可以用注解单独处理
        MAPPER.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    private Json() {
    }

    /**
     * Object -> json
     */
    public static String format(Object o) {
        try {
            return MAPPER.writeValueAsString(o);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * json -> T
     * 不支持泛型
     */
    public static <T> T parse(String json, Class<T> tClass) {
        try {
            return MAPPER.readValue(json, tClass);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(e);
        }
    }

    /**
     * json -> T
     * 支持泛型
     */
    public static <T> T parse(String json, TypeReference<T> typeReference) {
        try {
            return MAPPER.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(e);
        }
    }



    public static JsonNode parse(String json) {
        try {
            return MAPPER.readTree(json);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(e);
        }
    }

    public static <T> T parse(JsonNode jsonNode, Class<T> tClass) {
        try {
            return MAPPER.treeToValue(jsonNode, tClass);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(e);
        }
    }
}
