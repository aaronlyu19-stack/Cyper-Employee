package cn.caijiajia.channelcore.service.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * <pre>
 * bizflow参数中facts参数获取相关方法
 * </pre>
 *
 * @author wangtaotao
 * @date 2020/12/15
 */
public class FactsUtils {

    private static final String DEFAULT_STRING = "Null";

    /**
     * 获取facts中String
     *
     * @param facts
     * @param key
     * @return
     */
    public static String getFactsString(Map<String, Object> facts, String key) {
        if (facts.containsKey(key)) {
            Object o = facts.get(key);
            if (o != null) {
                String value = o.toString();
                return DEFAULT_STRING.equals(value) ? null : value;
            }
        }
        return null;
    }

    /**
     * 获取facts中String
     *
     * @param facts
     * @param key
     * @return
     */
    public static String getFactsString(Map<String, Object> facts, String key, String defaultValue) {
        if (facts.containsKey(key)) {
            String value = facts.get(key).toString();
            return DEFAULT_STRING.equals(value) ? defaultValue : value;
        }
        return defaultValue;
    }

    /**
     * 获取facts中Boolean
     *
     * @param facts
     * @param key
     * @return
     */
    public static Boolean getFactsBoolean(Map<String, Object> facts, String key) {
        if (facts.containsKey(key)) {
            Object o = facts.get(key);
            if (o != null) {
                String value = o.toString();
                return Boolean.parseBoolean(value);
            }
        }
        return Boolean.FALSE;
    }

    /**
     * 获取facts中Obj
     *
     * @param facts
     * @param key
     * @return
     */
    public static <T> T getFactsObj(Map<String, Object> facts, String key, TypeToken<T> type) {
        if (facts.containsKey(key)) {
            Object o = facts.get(key);
            if (o != null) {
                Gson gson = new GsonBuilder().create();
                String json;
                if (o instanceof String) {
                    json = o.toString();
                } else {
                    json = gson.toJson(o);
                }
                if (StringUtils.isNotBlank(json)) {
                    return gson.fromJson(json, type.getType());
                }
            }
        }
        return null;
    }
}
