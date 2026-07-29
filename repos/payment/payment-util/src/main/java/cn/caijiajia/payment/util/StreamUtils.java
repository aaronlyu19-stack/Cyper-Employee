package cn.caijiajia.payment.util;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * StreamUtils
 *
 * @author Chongming Zhou
 */
public class StreamUtils {

    /**
     * stream.filter 中去重
     *
     * @param keyExtractor 去重键
     * @param <T>          去重源数据类型
     *
     * @return Predicate
     */
    public static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Set<Object> seen = ConcurrentHashMap.newKeySet();
        return t -> seen.add(keyExtractor.apply(t));
    }

}
