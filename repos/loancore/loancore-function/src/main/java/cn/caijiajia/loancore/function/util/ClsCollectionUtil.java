package cn.caijiajia.loancore.function.util;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Comparator;

/**
 * <pre>
 * 集合工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/7/1
 */
public class ClsCollectionUtil {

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
            return collection.stream().filter(StreamUtil.distinctByKey(keyMapper)).collect(Collectors.toMap(keyMapper, valueMapper));
        }
        return Maps.newHashMap();
    }

    /**
     * 集合转map
     * 1. 增加非空判断
     * 2. 增加key去重
     */
    public static <T, K> Map<K, T> toMap(Collection<T> collection, Function<? super T, ? extends K> keyMapper) {
        if (CollectionUtils.isNotEmpty(collection)) {
            return collection.stream().filter(StreamUtil.distinctByKey(keyMapper))
                    .collect(Collectors.toMap(keyMapper, Function.identity()));
        }
        return Maps.newHashMap();
    }


    /**
     * 合并两个集合
     * 1. target为空时，之间返回source
     * 2. 否则，将source合并至target
     *
     * @param target 集合1
     * @param source 集合2
     * @return 合并结果
     */
    public static <T> List<T> addAllIfNotNull(List<T> target, List<T> source) {
        if (target == null) {
            target = Lists.newArrayList();
        }
        if (source != null) {
            target.addAll(source);
        }
        return target;
    }

    /**
     * 从对象集合中提取指定字段值到新的List
     *
     * @param collection 源集合
     * @param mapper 字段映射函数
     * @param <T> 源对象类型
     * @param <R> 结果对象类型
     * @return 提取的字段值列表
     */
    public static <T, R> List<R> extractToList(Collection<T> collection, Function<T, R> mapper) {
        if (CollectionUtils.isEmpty(collection)) {
            return Collections.emptyList();
        }
        return collection.stream()
                .map(mapper)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 从对象集合中提取指定字段值到新的List
     *
     * @param collection 源集合
     * @param mapper 字段映射函数
     * @param <T> 源对象类型
     * @param <R> 结果对象类型
     * @return 提取的字段值列表
     */
    public static <T, R> List<R> extractDistinctToList(Collection<T> collection, Function<T, R> mapper) {
        if (CollectionUtils.isEmpty(collection)) {
            return Collections.emptyList();
        }
        return collection.stream()
                .map(mapper)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 从集合A中移除在集合B中已存在的元素（根据指定字段比较）
     *
     * @param listA 待处理的集合A
     * @param listB 参照的集合B
     * @param keyExtractorA 用于比较的字段提取函数
     * @param keyExtractorB 用于比较的字段提取函数
     * @param <T> 集合A的元素类型
     * @param <U> 集合B的元素类型
     * @param <R> 用于比较的字段类型
     * @return 去重后的集合A
     */
    public static  <T, U, R> List<T> removeExisting(Collection<T> listA,
                                                    Collection<U> listB,
                                                    Function<T, R> keyExtractorA,
                                                    Function<U, R> keyExtractorB) {
        if (CollectionUtils.isEmpty(listA)) {
            return Collections.emptyList();
        }

        if (CollectionUtils.isEmpty(listB)) {
            return new ArrayList<>(listA);
        }

        // 将集合B的比较字段存入Set中，用于快速查找
        Set<R> existingKeys = listB.stream()
                .map(keyExtractorB)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 过滤集合A，保留不在集合B中的元素
        return listA.stream()
                .filter(item -> {
                    R key = keyExtractorA.apply(item);
                    return key != null && !existingKeys.contains(key);
                })
                .collect(Collectors.toList());
    }

    /**
     * 按两个字段组合去重
     *
     * @param list      原始数据列表
     * @param keyMapper1 第一个字段提取函数
     * @param keyMapper2 第二个字段提取函数
     * @param <T>       元素类型
     * @return 去重后的列表
     */
    public static <T, K1, K2> List<T> removeDuplicatesByTwoFields(
            List<T> list,
            Function<T, K1> keyMapper1,
            Function<T, K2> keyMapper2) {

        if (CollectionUtils.isEmpty(list)){
            return Collections.emptyList();
        }

        return new ArrayList<>(list.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        item -> new AbstractMap.SimpleEntry<>(keyMapper1.apply(item), keyMapper2.apply(item)),
                        item -> item,
                        (existing, replacement) -> existing // 保留第一个出现的元素
                ))
                .values());
    }

    /**
     * 从集合中剔除指定字段等于某个值的元素
     *
     * @param collection     源集合
     * @param fieldExtractor 字段提取函数
     * @param valueToRemove  要剔除的字段值
     * @param <T>            集合元素类型
     * @param <R>            字段值类型
     * @return 剔除后的集合
     */
    public static <T, R> List<T> removeByFieldValue(Collection<T> collection,
                                                    Function<T, R> fieldExtractor,
                                                    R valueToRemove) {
        if (CollectionUtils.isEmpty(collection)) {
            return Collections.emptyList();
        }

        return collection.stream()
                .filter(item -> {
                    R fieldValue = fieldExtractor.apply(item);
                    return !Objects.equals(fieldValue, valueToRemove);
                })
                .collect(Collectors.toList());
    }

    /**
     * 从集合A中移除在集合B中已存在的元素(根据两个字段组合比较)
     * 例如:根据订单号和凭证类型组合来剔除B集合中已存在的数据
     *
     * @param listA 待处理的集合A
     * @param listB 参照的集合B
     * @param keyExtractor1A 集合A的第一个字段提取函数(如:订单号)
     * @param keyExtractor2A 集合A的第二个字段提取函数(如:凭证类型)
     * @param keyExtractor1B 集合B的第一个字段提取函数(如:订单号)
     * @param keyExtractor2B 集合B的第二个字段提取函数(如:凭证类型)
     * @param <T> 集合A的元素类型
     * @param <U> 集合B的元素类型
     * @param <K1> 第一个字段类型
     * @param <K2> 第二个字段类型
     * @return 去重后的集合A
     */
    public static <T, U, K1, K2> List<T> removeExistingByTwoFields(
            Collection<T> listA,
            Collection<U> listB,
            Function<T, K1> keyExtractor1A,
            Function<T, K2> keyExtractor2A,
            Function<U, K1> keyExtractor1B,
            Function<U, K2> keyExtractor2B) {

        if (CollectionUtils.isEmpty(listA)) {
            return Collections.emptyList();
        }

        if (CollectionUtils.isEmpty(listB)) {
            return new ArrayList<>(listA);
        }

        // 将集合B的两个字段组合存入Set中,用于快速查找
        Set<AbstractMap.SimpleEntry<K1, K2>> existingKeys = listB.stream()
                .map(item -> new AbstractMap.SimpleEntry<>(
                        keyExtractor1B.apply(item),
                        keyExtractor2B.apply(item)))
                .filter(entry -> entry.getKey() != null && entry.getValue() != null)
                .collect(Collectors.toSet());

        // 过滤集合A,保留不在集合B中的元素
        return listA.stream()
                .filter(item -> {
                    K1 key1 = keyExtractor1A.apply(item);
                    K2 key2 = keyExtractor2A.apply(item);
                    if (key1 == null || key2 == null) {
                        return false;
                    }
                    AbstractMap.SimpleEntry<K1, K2> compositeKey = new AbstractMap.SimpleEntry<>(key1, key2);
                    return !existingKeys.contains(compositeKey);
                })
                .collect(Collectors.toList());
    }

    /**
     * 判断两个集合在指定字段上是否完全一致（忽略顺序、重复项）
     *
     * @param collectionA 第一个集合
     * @param collectionB 第二个集合
     * @param extractorA  从第一个集合提取字段
     * @param extractorB  从第二个集合提取字段
     * @param <T>         第一个集合元素类型
     * @param <U>         第二个集合元素类型
     * @param <R>         字段类型（如 String, Long 等）
     * @return true 表示字段值集合完全一致
     */
    public static <T, U, R> boolean fieldsEqual(Collection<T> collectionA,
                                                   Collection<U> collectionB,
                                                   Function<T, R> extractorA,
                                                   Function<U, R> extractorB) {
        if (collectionA == null && collectionB == null) {
            return true;
        }
        if (collectionA == null || collectionB == null) {
            return false;
        }

        Set<R> setA = collectionA.stream()
                .map(extractorA)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<R> setB = collectionB.stream()
                .map(extractorB)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        return setA.equals(setB);
    }
    /**
     * 合并两个集合
     * 1. target为空时，之间返回source
     * 2. 否则，将source合并至target
     *
     * @param target 集合1
     * @param source 集合2
     * @return 合并结果
     */
    public static <T, R> Map<T, R> addAllIfNotNull(Map<T, R> target, Map<T, R> source) {
        if (target == null) {
            target = Maps.newHashMap();
        }
        if (source != null) {
            target.putAll(source);
        }
        return target;
    }


    public static <T> List<T> convertEntryList(List<String> lines,
                                               String field,
                                               String split,
                                               Class<T> entityClass) {
        if (lines.isEmpty()){
            return Collections.emptyList();
        }
        List<Map<String, String>> lineMappings = lines.stream()
                .map(line -> buildFieldMap(field, split, line))
                .collect(Collectors.toList());
        return convertEntryList(lineMappings, entityClass);
    }

    /**
     * 将Map数据转换为实体对象
     *
     * @param lines 待转换的行
     * @param entityClass 目标实体
     * @param <T> 实体类型
     * @return 实体对象集合
     */
    public static <T> List<T> convertEntryList(List<Map<String, String>> lines, Class<T> entityClass) {
        if (lines.isEmpty()){
            return Collections.emptyList();
        }
        return lines.stream()
                .map(line -> JSON.parseObject(JSON.toJSONString(line), entityClass))
                .collect(Collectors.toList());
    }

    /**
     * 构建字段映射关系
     *
     * @param fieldList 字段列表
     * @param delimiter 分隔符
     * @param line 待处理的行
     * @return 字段映射关系
     */
    public static Map<String, String> buildFieldMap(String fieldList, String delimiter, String line) {
        String[] items = line.split(delimiter);
        Map<String, String> map = Maps.newLinkedHashMap();
        int i = 0;

        for (String field : fieldList.split(delimiter)) {
            if (i >= items.length) {
                break;
            }
            map.put(field, items[i]);
            i++;
        }

        return map;
    }

    /**
     * 按指定字段对对象列表进行排序（支持升序/降序）
     *
     * @param collection 待排序的集合
     * @param keyExtractor 字段提取函数（用于获取排序依据的字段）
     * @param ascending true表示升序，false表示降序
     * @param <T> 集合元素类型
     * @param <R> 排序字段类型（必须实现Comparable接口）
     * @return 排序后的新列表
     */
    public static <T, R extends Comparable<? super R>> List<T> sortByFieldWithOrder(
            Collection<T> collection,
            Function<T, R> keyExtractor,
            boolean ascending) {
        if (CollectionUtils.isEmpty(collection)) {
            return Collections.emptyList();
        }

        Comparator<T> comparator = ascending
                ? Comparator.comparing(keyExtractor, Comparator.nullsLast(Comparator.naturalOrder()))
                : Comparator.comparing(keyExtractor, Comparator.nullsLast(Comparator.reverseOrder()));

        return collection.stream()
                .filter(Objects::nonNull)
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    /**
     * 从对象列表中提取指定字段的最小值
     * @param list 待处理的对象列表
     * @param fieldExtractor 字段提取函数
     * @param <T> 对象类型
     * @param <R> 字段类型（必须实现Comparable接口）
     * @return 最小值
     */
    public static <T, R extends Comparable<? super R>> R getMinByField(List<T> list, Function<T, R> fieldExtractor) {
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.stream()
                .map(fieldExtractor)
                .min(Comparator.naturalOrder())
                .orElse(null);
    }

}
