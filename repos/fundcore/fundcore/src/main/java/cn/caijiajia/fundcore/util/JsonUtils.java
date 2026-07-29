package cn.caijiajia.fundcore.util;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 黄士民
 * @date 2025/12/18 11:24
 */
@Slf4j
public class JsonUtils {

    /**
     * 根据paramKeys提取数据
     * paramKeys使用JsonPath表达式，如：$.uid、$.data.photo1
     */
    public static JSONObject extractDataByParamKeyMap(Object result, Map<String, String> resultParseKeys) {
        // 如果有多个paramKey，返回json
        JSONObject extractedData = new JSONObject();
        if (result == null || MapUtils.isEmpty(resultParseKeys)) {
            return extractedData;
        }

        for (Map.Entry<String, String> stringStringEntry : resultParseKeys.entrySet()) {
            String key = stringStringEntry.getKey();
            Object value = JsonUtils.extractValueByJsonPath(result, stringStringEntry.getValue());
            extractedData.put(key, value);
        }

        log.info("提取多个Map参数的值：{}", extractedData);
        return extractedData;
    }

    /**
     * 根据paramKeys提取数据
     * paramKeys使用JsonPath表达式，如：$.uid、$.data.photo1
     */
    public static Object extractDataByParamKeys(Object result, List<String> outPutParams) {
        if (result == null || outPutParams == null || outPutParams.isEmpty()) {
            return result;
        }

        // 如果有多个paramKey，返回json
        JSONObject extractedData = new JSONObject();
        for (String paramKey : outPutParams) {
            Object value = JsonUtils.extractValueByJsonPath(result, paramKey);
            // 提取paramKey中的最后一个key作为map的key
            String mapKey = JsonUtils.getLastKeyFromPath(paramKey);
            extractedData.put(mapKey, value);
        }

        log.info("提取多个参数的值：{}", extractedData);
        return extractedData;
    }

    /**
     * 从JsonPath中提取最后一个key
     * 例如：$.data.photo1 -> photo1
     */
    public static String getLastKeyFromPath(String path) {
        if (StringUtils.isBlank(path)) {
            return path;
        }

        String[] parts = path.split("\\.");
        return parts[parts.length - 1];
    }

    /**
     * 使用JsonPath提取值
     */
    public static Object extractValueByJsonPath(Object result, String path) {
        try {
            // 处理JsonPath表达式
            if (path.startsWith("$.")) {
                return JSONPath.eval(result, path);
            } else {
                // 如果不是JsonPath表达式，尝试作为普通key处理
                if (result instanceof Map) {
                    return ((Map<?, ?>) result).get(path);
                }
                return null;
            }
        } catch (Exception e) {
            log.warn("使用JsonPath提取数据失败，path={}", path, e);
            return null;
        }
    }
}
