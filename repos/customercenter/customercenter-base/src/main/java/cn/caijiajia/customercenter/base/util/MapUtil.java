package cn.caijiajia.customercenter.base.util;

import java.util.HashMap;
import java.util.Map;

/**
 * Map 工具类
 *
 * @author 付晓飞
 * @date 2024/5/11 5:29 下午
 */
public class MapUtil {

    /**
     * 创建一个包含单个键值对的Map。
     *
     * @param key   该Map中键的实例。
     * @param value 该Map中值的实例。
     * @param <K>   Map键的类型。
     * @param <V>   Map值的类型。
     * @return 包含给定键值对的Map实例。
     */
    public static <K, V> Map<K, V> of(K key, V value) {
        Map<K, V> map = new HashMap<>(1);
        map.put(key, value);
        return map;
    }

    /**
     * 创建并返回一个包含两个键值对的HashMap。
     *
     * @param k1  第一个键，类型为K。
     * @param k2  第二个键，类型为K。
     * @param v1  第一个键对应的值，类型为V。
     * @param v2  第二个键对应的值，类型为V。
     * @param <K> Map键的类型。
     * @param <V> Map值的类型。
     * @return 包含两个键值对的HashMap实例。
     */
    public static <K, V> Map<K, V> of(K k1, V v1, K k2, V v2) {
        Map<K, V> map = new HashMap<>(1);
        map.put(k1, v1);
        map.put(k2, v2);
        return map;
    }

}
