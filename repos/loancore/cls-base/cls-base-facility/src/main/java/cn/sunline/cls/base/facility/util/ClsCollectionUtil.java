package cn.sunline.cls.base.facility.util;

import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    public static  <T, K, U> Map<K, U> toMap(Collection<T> collection, Function<? super T, ? extends K> keyMapper, Function<? super T, ? extends U> valueMapper) {
        if (CollectionUtils.isNotEmpty(collection)) {
            return collection.stream().filter(StreamUtil.distinctByKey(keyMapper)).collect(Collectors.toMap(keyMapper, valueMapper));
        }
        return Maps.newHashMap();
    }
}
