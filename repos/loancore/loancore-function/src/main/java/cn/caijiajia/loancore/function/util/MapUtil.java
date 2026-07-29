package cn.caijiajia.loancore.function.util;


import java.util.Map;
import java.util.Optional;

/**
 * <pre>
 * map相关工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/14
 */
public class MapUtil {

    /**
     * 获取map中key对应的value
     * <p>
     * 此方法使用Optional包装返回值，以优雅地处理null值情况使用Optional.empty()返回空Optional，
     * 而不是直接返回null这样可以提高代码的可读性和健壮性
     *
     * @param key 要查找的键
     * @param map 包含键值对的map
     * @return 包含key对应的value的Optional对象如果map为null或空，或者key不存在于map中，则返回空的Optional对象
     */
    public static <K, V> Optional<V> getOptional(K key, Map<K, V> map) {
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
