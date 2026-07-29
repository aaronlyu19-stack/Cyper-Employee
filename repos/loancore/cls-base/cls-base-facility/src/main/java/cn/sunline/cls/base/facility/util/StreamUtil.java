package cn.sunline.cls.base.facility.util;


import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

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
     * 按指定元素去重
     *
     * @param keyExtractor
     * @param <T>
     * @return
     */
    public static <T,K> Predicate<T> distinctByKey(Function<? super T, ? extends K> keyExtractor) {
        Map<Object, Boolean> concurrentHashMap = new ConcurrentHashMap<>();
        return t -> concurrentHashMap.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

}
