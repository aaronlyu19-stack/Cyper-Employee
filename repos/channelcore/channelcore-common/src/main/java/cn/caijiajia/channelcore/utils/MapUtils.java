package cn.caijiajia.channelcore.utils;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * <pre>
 * map集合工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/8/4
 */
public class MapUtils {

    /**
     * 判断key是否存在,如果存在执行function
     *
     * @param map
     * @param key
     * @param function
     * @param <T>
     * @param <R>
     * @return
     */
    public static <T, R> R executeIfAbsent(Map<String, T> map, String key, Function<T, R> function) {
        if (map.containsKey(key)) {
            return function.apply(map.get(key));
        }
        return null;
    }

    /**
     * 判断key是否存在,如果存在执行consumer
     *
     * @param map
     * @param key
     * @param consumer
     * @param <T>
     */
    public static <T> void executeIfAbsent(Map<String, T> map, String key, Consumer<T> consumer) {
        if (map.containsKey(key)) {
            consumer.accept(map.get(key));
        }
    }
}
