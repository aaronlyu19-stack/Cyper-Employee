package cn.caijiajia.payment.util;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;
import org.springframework.vault.support.JsonMapFlattener;

import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Slf4j
public class FieldCompareUtil {


    /**
     * 修改前
     */
    public static final String BEFORE = "before";

    /**
     * 修改后
     */
    public static final String AFTER = "after";

    /**
     * 判断是否是基础数据类型的包装类型
     *
     * @param clz
     * @return
     */
    public static boolean isWrapClass(Class clz) {
        try {
            return ((Class) clz.getField("TYPE").get(null)).isPrimitive();
        } catch (Exception e) {
            return false;
        }
    }


    /**
     * 如果对象中包含 list 请自己对比好在放入对象两个对象中
     * 如果 origin 是 Map key 必须为 String 类型
     * @param before Map<String, ? extends Object> originMap 不能为空
     * @param after Map<String, ? extends Object> targetMap 不能为空
     * @param ignoreArr
     */
    public static  Map<String,Map<String,? extends Object>>  compareFields3(Map<String,? extends Object> before, Map<String,? extends Object> after, String[] ignoreArr){

        Map<String, Map<String,? extends Object>> result = Maps.newHashMap();
        if (before == null && after == null){
            return result;
        }
        if (before == null){
            after = filterIgnore(after,ignoreArr);
            result.put(AFTER, after);
            return result;
        }

        if (after == null){
            before =  filterIgnore(before,ignoreArr);
            result.put(BEFORE, before);
            return result;
        }

        // 先过滤调不比较的属性
        after = filterIgnore(after,ignoreArr);
        before = filterIgnore(before,ignoreArr);
        Iterator<? extends Map.Entry<String, ?>> it = before.entrySet().iterator();
        while(it.hasNext()){
            Map.Entry<String, ? extends Object> entry = it.next();
            String key = entry.getKey();
            // 数组不处理
            if (key.contains("[")){
                continue;
            }
            Object value = entry.getValue();
            if (after.containsKey(key)){
                Object afterValue = after.get(key);
                if (value.equals(afterValue)){
                    after.remove(key);
                    it.remove();
                }
            }
        }
        result.put(BEFORE, before);
        result.put(AFTER, after);
        return result;
    }

    public static Map<String, ? extends Object> filterIgnore(Map<String, ? extends Object>  filterMap,String[] ignoreArr){
        Assert.notNull(filterMap,"filterMap不能为空");
        if (ignoreArr == null || ignoreArr.length <= 0){
            return filterMap;
        }
        filterMap = JsonMapFlattener.flatten(JSON.parseObject(JSON.toJSONString(filterMap)));
        List<String> ignoreList = Arrays.asList(ignoreArr);
        Iterator<? extends Map.Entry<String, ?>> it = filterMap.entrySet().iterator();
        while(it.hasNext()){
            Map.Entry<String, ? extends Object> entry = it.next();
            String key = entry.getKey();
            String[] keys = key.split("\\.");
            for (int i = 0; i < keys.length; i++) {
                if (ignoreList.contains(keys[i])){
                    it.remove();
                    break;
                }
            }
        }
        return filterMap;
    }


    /**
     * 如果对象中包含 list 请自己对比好在放入对象两个对象中
     * @param before
     * @param after
     * @param ignoreArr
     */
    public static  Map<String, Map<String, Object>>  compareFields2(Object before, Object after, String[] ignoreArr){
        Assert.notNull(before, "before must not be null");
        Assert.notNull(after, "after must not be null");
        Map<String, Map<String, Object>> result = Maps.newHashMap();
        Map<String,Object> beforeMap = JsonMapFlattener.flatten(JSON.parseObject(JSON.toJSONString(before)));
        Map<String,Object> afterMap = JsonMapFlattener.flatten(JSON.parseObject(JSON.toJSONString(after)));
        filterIgnore(beforeMap,ignoreArr);
        filterIgnore(afterMap,ignoreArr);
        Iterator<Map.Entry<String, Object>> it = beforeMap.entrySet().iterator();
        while(it.hasNext()){
            Map.Entry<String, Object> entry = it.next();
            String key = entry.getKey();
            if (key.contains("[")){
                // 数组不处理
                continue;
            }
            Object value = entry.getValue();
            if (afterMap.containsKey(key)){
                Object afterValue = afterMap.get(key);
                if (value.equals(afterValue)){
                    afterMap.remove(key);
                    it.remove();
                }
            }
        }
        result.put(BEFORE, beforeMap);
        result.put(AFTER, afterMap);
        return result;
    }
}
