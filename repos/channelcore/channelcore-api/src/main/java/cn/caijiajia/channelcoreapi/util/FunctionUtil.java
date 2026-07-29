package cn.caijiajia.channelcoreapi.util;

import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * <pre>
 * 函数式编程工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
public class FunctionUtil {

    /**
     * 按指定元素去重
     *
     * @param keyExtractor 获取去重元素
     * @param <T>          元素类型
     * @return 函数
     */
    public static <T, K> Predicate<T> distinctByKey(Function<? super T, ? extends K> keyExtractor) {
        Map<Object, Boolean> concurrentHashMap = new ConcurrentHashMap<>();
        return t -> concurrentHashMap.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

    /**
     * 调用函数委托方法
     * 有出参和入参
     *
     * @param func 执行函数
     * @param t    入参
     * @param <T>  入参泛型
     * @param <R>  出参泛型
     * @return 返回值
     */
    public static <T, R> R apply(T t, Function<T, R> func, int errorCode, String errorMsg) {
        try {
            return func.apply(t);
        } catch (Throwable e) {
            throw handleThrowable(e, errorCode, errorMsg);
        }
    }

    /**
     * 调用函数委托方法
     * 无出参
     *
     * @param consumer 执行函数
     * @param <T>      入参泛型
     */
    public static <T> void apply(T t, Consumer<T> consumer, int errorCode, String errorMsg) {
        try {
            consumer.accept(t);
        } catch (Throwable e) {
            throw handleThrowable(e, errorCode, errorMsg);
        }
    }


    /**
     * 调用函数委托方法
     * 无入参
     *
     * @param supplier 执行函数
     * @param <R>      出参泛型
     * @return 返回值
     */
    public static <R> R apply(Supplier<R> supplier, int errorCode, String errorMsg) {
        try {
            return supplier.get();
        } catch (Throwable e) {
            throw handleThrowable(e, errorCode, errorMsg);
        }
    }


    /**
     * 调用函数委托方法
     * 无入参
     * 无出参
     *
     * @param runnable 执行函数
     */
    public static void apply(Runnable runnable, int errorCode, String errorMsg) {
        try {
            runnable.run();
        } catch (Throwable e) {
            throw handleThrowable(e, errorCode, errorMsg);
        }
    }

    private static ApiBizException handleThrowable(Throwable e, int errorCode, String errorMsg) {
        String clientMessage = e.getMessage();
        if (e instanceof HttpClientException) {
            HttpClientException httpClientException = (HttpClientException) e;
            String errorBody = httpClientException.getErrorBody();
            clientMessage = Optional.ofNullable(errorBody).map(JSON::parseObject)
                    .map(json -> json.getString("developerMessage")).orElse(e.getMessage());

        } else if (e instanceof CjjException) {
            CjjException cjjException = (CjjException) e;
            clientMessage = cjjException.getDeveloperMessage();
        }
        return new ApiBizException(errorCode, errorMsg + "_" + clientMessage, e);
    }

    /**
     * 构建Map
     * <p>
     * keyMapper、valueMapper都可能为null，其中一个为空则返回空集合
     * 当出现重复key时，使用后者覆盖前者的策略。
     * </p>
     *
     * @param list        集合
     * @param keyMapper   Map的 key
     * @param valueMapper Map的 value
     * @param <T>         集合元素类型
     * @param <K>         Map的 key 的类型
     * @param <U>         Map的 value 的类型
     * @return Map
     */
    public static <T, K, U> Map<K, U> buildMap(List<T> list,
                                               Function<? super T, ? extends K> keyMapper,
                                               Function<? super T, ? extends U> valueMapper) {
        // keyMapper、valueMapper都可能为null，其中一个为空则返回空集合
        if (CollectionUtils.isEmpty(list) || keyMapper == null || valueMapper == null) {
            return Collections.emptyMap();
        }
        // 当出现重复key时，使用后者覆盖前者的策略。
        return list.stream().collect(Collectors.toMap(keyMapper, valueMapper, (existing, replacement) -> replacement));
    }
}
