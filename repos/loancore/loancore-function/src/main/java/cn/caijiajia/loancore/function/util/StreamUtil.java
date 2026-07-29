package cn.caijiajia.loancore.function.util;


import cn.caijiajia.loancore.common.constant.CommonSymbolConstant;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * <pre>
 * java8 stream自定义工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/6/21
 */
public class StreamUtil {

    /**
     * 根据指定的元素去重
     *
     * @param keyExtractor 一个函数，用于从类型T的元素中提取键值
     * @param <T>          被去重的元素类型
     * @param <K>          从元素中提取的键值类型
     * @return 返回一个Predicate，该Predicate用于过滤重复元素
     */
    public static <T, K> Predicate<T> distinctByKey(Function<? super T, ? extends K> keyExtractor) {
        Map<Object, Boolean> concurrentHashMap = new ConcurrentHashMap<>();
        return t -> concurrentHashMap.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

}
