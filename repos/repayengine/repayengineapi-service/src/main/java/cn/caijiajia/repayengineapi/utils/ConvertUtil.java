package cn.caijiajia.repayengineapi.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 对象转换
 * @description: 对象转换
 * @author: wuqingwu
 * @create: 2024/09/20 11:01
 */
public class ConvertUtil {


    /**
     * 对象转换
     * @param sources 原始对象
     * @param converter 转换器
     * @param <S> 对象前值
     * @param <T> 对象后值
     * @return 对象
     */
    public static <S, T> List<T> convert(Collection<S> sources, Converter<S, T> converter) {
        if (sources == null) {
            return null;
        }

        if (sources.isEmpty()) {
            return Lists.newArrayList();
        }

        List<T> result = new ArrayList<>(sources.size());
        for (S s : sources) {
            result.add(converter.convert(s));
        }
        return result;
    }

    /**
     * 对象转换
     * @param sources 原始值
     * @param clazz class
     * @param modelMapper 装换实例
     * @param <S> 前值
     * @param <T> 后值
     * @return 对象
     */
    public static <S, T> List<T> convertByMapper(Collection<S> sources, Class<T> clazz, ModelMapper modelMapper) {
        if (sources == null) {
            return null;
        }

        if (sources.isEmpty()) {
            return Lists.newArrayList();
        }
        List<T> result = new ArrayList<>(sources.size());
        for (S s : sources) {
            result.add(modelMapper.map(s, clazz));
        }

        return result;
    }

    /**
     * string 转 map
     * @param extStr 字符串
     * @return map对象
     */
    public static Map<String, String> convertExtInfo(String extStr) {
        if (StringUtils.isBlank(extStr)) {
            return Maps.newHashMap();
        }
        Map<String, String> map = Maps.newHashMap();
        JSONObject extend = JSON.parseObject(extStr);
        if (extend == null) {
            extend = new JSONObject();
        }
        extend.forEach((key, value) -> map.put(key, value.toString()));
        return map;
    }
}
