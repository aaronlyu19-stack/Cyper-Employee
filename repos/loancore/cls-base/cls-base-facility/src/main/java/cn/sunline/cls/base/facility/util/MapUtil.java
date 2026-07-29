package cn.sunline.cls.base.facility.util;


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

    /**
     * 获取map中key对应的value
     * @param key
     * @param map
     * @param <T>
     * @return
     */
    public static <T> Optional<T> getIntegerOptional(Integer key, Map<Integer, T> map) {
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
