package cn.caijiajia.repayfront.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;

import java.util.List;
import java.util.TreeMap;

/**
 * <pre>
 * json工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/1
 */
@Slf4j
public class JsonUtil {


    /**
     * 比较两个对象是否相等。
     *
     * @param source 源对象，需要进行比较的对象。
     * @param target 目标对象，与源对象进行比较的对象。
     * @param keys   需要排除的字段列表，字段名列表。
     * @return 如果两个对象在指定字段上相等，则返回true；否则返回false。
     */
    public static boolean areEqual(Object source, Object target, List<String> keys) {
        // 检查输入对象是否为null
        if (!ObjectUtils.allNotNull(source, target)) {
            log.warn("contrast inconformity by object null");
            return false;
        }
        // 将源对象和目标对象转换为JSON对象，并提取指定字段形成树形结构
        final JSONObject sourceJson = JSONObject.parseObject(JSONObject.toJSONString(source));
        final TreeMap<Object, Object> sourceTreeMap = toTreeMap(sourceJson, keys);
        final JSONObject targetJson = JSONObject.parseObject(JSONObject.toJSONString(target));
        final TreeMap<Object, Object> targetTreeMap = toTreeMap(targetJson, keys);
        // 序列化树形结构后的对象，并比较序列化结果是否相等
        String serializedSource = JSON.toJSONString(sourceTreeMap);
        String serializedTarget = JSON.toJSONString(targetTreeMap);
        final boolean equals = serializedSource.equals(serializedTarget);
        // 如果比较不相等，则记录日志
        if (!equals) {
            log.warn(String.format("contrast inconformity by source %s and target %s", serializedSource, serializedTarget));
        }
        return equals;
    }


    /**
     * 将JSONObject转换为TreeMap。
     *
     * @param sourceJson JSONObject类型的源数据。
     * @param keys       需要包含在TreeMap中的键的列表。如果为空或不包含特定键，则将所有键值对添加到TreeMap中。
     * @return 一个按照键排序的TreeMap，包含源JSON对象中指定的键值对。
     */
    private static TreeMap<Object, Object> toTreeMap(JSONObject sourceJson, List<String> keys) {
        // 创建一个空的TreeMap以存储结果
        final TreeMap<Object, Object> sourceTreeMap = new TreeMap<>();
        // 遍历JSON对象的所有键值对
        sourceJson.getInnerMap().forEach((key, value) -> {
            // 如果指定的键列表为空或当前键不在列表中，则将键值对添加到TreeMap中
            if (CollectionUtils.isEmpty(keys) || !keys.contains(key)) {
                sourceTreeMap.put(key, value);
            }
        });
        return sourceTreeMap;
    }


}
