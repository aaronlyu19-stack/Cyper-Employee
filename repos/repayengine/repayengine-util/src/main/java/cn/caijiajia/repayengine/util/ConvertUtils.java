package cn.caijiajia.repayengine.util;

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
 * @author houjun
 * @date 2018/5/16 18:56ls
 */
public class ConvertUtils {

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
