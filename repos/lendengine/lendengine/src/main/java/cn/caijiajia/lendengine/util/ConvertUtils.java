package cn.caijiajia.lendengine.util;

import cn.caijiajia.lendengine.base.Converter;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.cglib.beans.BeanMap;

import java.beans.BeanInfo;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.util.*;

/**
 * @Auther: houjun
 * @Date: 2018/5/16 18:56
 * @Description:
 */
@Slf4j
public class ConvertUtils {

    private ConvertUtils() {
    }

    public static <S, T> List<T> convert(Collection<S> sources, Converter<S, T> converter) {
        if (sources == null)
            return null;

        if (sources.size() == 0)
            return Collections.emptyList();

        List<T> result = new ArrayList<>(sources.size());
        for (S s : sources) {
            result.add(converter.convert(s));
        }
        return result;
    }

    public static <S, T> List<T> convertByMapper(Collection<S> sources, Class<T> clazz, ModelMapper modelMapper) {
        if (sources == null)
            return null;

        if (sources.size() == 0)
            return Collections.emptyList();
        List<T> result = new ArrayList<>(sources.size());
        for (S s : sources) {
            result.add(modelMapper.map(s, clazz));
        }

        return result;
    }

    public static Map<String, Object> convertBean2Map(Object obj) {
        if (obj == null) {
            return null;
        }

        Map<String, Object> map = new HashMap<>();
        try {
            BeanInfo beanInfo = Introspector.getBeanInfo(obj.getClass());
            PropertyDescriptor[] propertyDescriptors = beanInfo.getPropertyDescriptors();
            for (PropertyDescriptor property : propertyDescriptors) {
                String key = property.getName();
                if (key.compareToIgnoreCase("class") == 0) {
                    continue;
                }
                Method getter = property.getReadMethod();
                Object value = getter != null ? getter.invoke(obj) : null;
                map.put(key, value);
            }
        } catch (Exception e) {
            log.warn("convertBean2Map error.", e);
        }
        return map;
    }

    public static String toJsonString(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof String) {
            return (String) obj;
        }
        return JSON.toJSONString(obj);
    }

    public static JSONObject toJsonObj(String jsonStr) {
        if (StringUtils.isBlank(jsonStr)) {
            return null;
        }
        return JSONObject.parseObject(jsonStr);
    }

    private static <T> Map<String, String> beanToMap(T bean, boolean ignoreNullValue) {
        BeanMap beanMap = BeanMap.create(bean);
        Map<String, String> map = new HashMap<>(beanMap.size());
        beanMap.forEach((key, value) -> {
            if (ignoreNullValue && Objects.nonNull(value)) {
                map.put(String.valueOf(key), String.valueOf(value));
            }
            if (!ignoreNullValue) {
                map.put(String.valueOf(key), value == null ? null : String.valueOf(value));
            }
        });
        return map;
    }

    /**
     * 忽略空值
     *
     * @param bean
     * @param <T>
     * @return
     */
    public static <T> Map<String, String> beanToMapIgnoreNullValue(T bean) {
        return beanToMap(bean, true);
    }

    /**
     * 不忽略空值
     *
     * @param bean
     * @param <T>
     * @return
     */
    public static <T> Map<String, String> beanToMapNotIgnoreNullValue(T bean) {
        return beanToMap(bean, false);
    }

    /**
     * json 字符串转Map
     *
     * @param jsonStr map JSON字符串
     * @return map
     */
    public static Map<String, Object> toMap(String jsonStr) {
        if (jsonStr == null) {
            return null;
        }
        JSONObject jo = JSON.parseObject(jsonStr);
        Map<String, Object> map = new HashMap<>();
        for (Map.Entry entry : jo.entrySet()) {
            map.put(String.valueOf(entry.getKey()), entry.getValue());
        }
        return map;
    }
}
