package cn.caijiajia.channelcoreapi.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

/**
 * <pre>
 * 字符串相关工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/1
 */
@Slf4j
public class StringUtil {

    /**
     * 判断字符串数组中是否有重复的元素
     *
     * @param strings 字符串数组
     * @return boolean
     */
    public static boolean hasNoDuplicates(String[] strings) {
        Set<String> set = new HashSet<>(Arrays.asList(strings));
        // 比较 HashSet 的大小和原始数组的大小
        return set.size() == strings.length;
    }

    /**
     * 过滤掉 JSON 字符串中的指定字段
     *
     * @param jsonStr        json 字符串
     * @param fieldsToIgnore 需要忽略的字段
     * @return String
     */
    public static String filterJsonFields(String jsonStr, String... fieldsToIgnore) {
        try {
            Object obj = JSONObject.parse(jsonStr);
            Set<String> ignoreSet = new HashSet<>();
            if (fieldsToIgnore != null) {
                for (String field : fieldsToIgnore) {
                    if (field != null) {
                        ignoreSet.add(field);
                    }
                }
            }
            if (obj instanceof JSONObject) {
                // 如果是 JSONObject 类型，调用递归方法处理
                filterJsonObject((JSONObject) obj, ignoreSet);
            } else if (obj instanceof JSONArray) {
                // 如果是 JSONArray 类型，遍历数组并处理每个元素
                filterJsonArray((JSONArray) obj, ignoreSet);
            }
            return obj.toString();
        } catch (JSONException e) {
            log.error("filterJsonFields error", e);
            return jsonStr;
        }
    }

    private static void filterJsonObject(JSONObject jsonObject, Set<String> fieldsToIgnore) {
        if (jsonObject == null) {
            return;
        }
        // 移除需要忽略的字段
        for (String field : fieldsToIgnore) {
            jsonObject.remove(field);
        }
        // 使用迭代器遍历 keySet，避免 ConcurrentModificationException
        for (Iterator<String> it = jsonObject.keySet().iterator(); it.hasNext(); ) {
            String key = it.next();
            Object value = jsonObject.get(key);
            if (value instanceof JSONObject) {
                filterJsonObject((JSONObject) value, fieldsToIgnore);
            } else if (value instanceof JSONArray) {
                filterJsonArray((JSONArray) value, fieldsToIgnore);
            }
        }
    }

    private static void filterJsonArray(JSONArray jsonArray, Set<String> fieldsToIgnore) {
        if (jsonArray == null) {
            return;
        }
        // 遍历 JSONArray 中的每个元素
        for (int i = 0; i < jsonArray.size(); i++) {
            Object element = jsonArray.get(i);
            if (element instanceof JSONObject) {
                filterJsonObject((JSONObject) element, fieldsToIgnore);
            } else if (element instanceof JSONArray) {
                filterJsonArray((JSONArray) element, fieldsToIgnore);
            }
        }
    }
}
