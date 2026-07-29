package cn.caijiajia.customercenter.base.util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 流过滤相关通用工具类
 *
 * @author 黄昊
 * @date 2024/5/22 11:27 AM
 */
public class StreamFilterUtils {

    /**
     * 使用流对List<Object>按属性过滤，通过提供的函数keyExtractor提取元素的特性，确保最终结果中该特性的值是唯一的。
     * 这个方法通常用于去重操作，依据的是元素的某个属性而非元素本身。
     *
     * @param keyExtractor 一个函数，用于根据输入的元素提取其特性的值。这个特性值将用于比较和去重。
     * @param <T>          输入元素的类型。
     * @return 返回一个Predicate<T>，用于判断给定的元素是否满足条件（即该元素的特性值在结果集中是唯一的）。
     */
    public static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Map<Object, Boolean> seen = new ConcurrentHashMap<>();
        //putIfAbsent方法添加键值对，如果map集合中没有该key对应的值，则直接添加，并返回null，如果已经存在对应的值，则依旧为原来的值。
        //如果返回null表示添加数据成功(不重复)，不重复(null==null :TRUE)
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }
}
