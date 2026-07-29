package cn.caijiajia.channelcoreapi.util;

import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 集合工具类
 *
 * @author wangtaotao
 */
public class CollectionUtil {

    /**
     * 集合转map
     * 1. 增加非空判断
     * 2. 增加key去重
     *
     * @param collection  原集合
     * @param keyMapper   a mapping function to produce keys
     * @param valueMapper a mapping function to produce values
     * @return map结果
     */
    public static <T, K, U> Map<K, U> toMap(Collection<T> collection, Function<? super T, ? extends K> keyMapper, Function<? super T, ? extends U> valueMapper) {
        if (CollectionUtils.isNotEmpty(collection)) {
            return collection.stream().filter(FunctionUtil.distinctByKey(keyMapper)).collect(Collectors.toMap(keyMapper, valueMapper));
        }
        return Maps.newHashMap();
    }

    /**
     * 获取map中key对应的value
     * @param key
     * @param map
     * @param <T>
     * @return
     */
    public static <T> Optional<T> getOptional(String key, Map<String, T> map) {
        if (map == null || map.isEmpty()) {
            return Optional.empty();
        }
        return map.entrySet()
                .stream()
                .filter(entry -> entry.getKey().equals(key))
                .map(Map.Entry::getValue)
                .findFirst();
    }
}