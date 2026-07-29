package cn.caijiajia.channelcore.difference.tckj.util;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

/**
 * 签名内容处理
 *
 * @author wangtaotao
 */
@Slf4j
public class SignContentUtil {

    /**
     * 过滤掉部分不需要进行签名的参数,并进行排序
     *
     * @param map
     * @return
     */
    private static TreeMap<String, Object> preFilter(Map<String, Object> map, Set<String> filterParams) {
        TreeMap<String, Object> result = Maps.newTreeMap();
        Iterator<Map.Entry<String, Object>> iterator = map.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Object> entry = iterator.next();
            String key = entry.getKey();
            Object value = entry.getValue();
            if (filterParams.contains(key) && !Objects.isNull(value) && StringUtils.isNotBlank(JSON.toJSONString(value))) {
                result.put(key, value);
            }
        }
        return result;
    }

    /**
     * 对签名转换升序排序
     *
     * @param params
     * @return
     */
    public static String getSignContent(Map<String, Object> params) {
        TreeMap<String, Object> afterFilter = new TreeMap<>(params);
        return Joiner.on("&").withKeyValueSeparator("=").join(afterFilter);
    }

    /**
     * 对签名转换升序排序
     *
     * @param paramObj
     * @return
     */
    public static String getSignContent(Object paramObj) {
        Set<String> filterParams = SignObjectUtil.getNeedSignFields(paramObj.getClass());
        ObjectMapper m = new ObjectMapper();
        Map<String, Object> mappedObject = m.convertValue(paramObj, Map.class);
        TreeMap<String, Object> treeMap = preFilter(mappedObject, filterParams);
        return getSignContent(treeMap);
    }
}
