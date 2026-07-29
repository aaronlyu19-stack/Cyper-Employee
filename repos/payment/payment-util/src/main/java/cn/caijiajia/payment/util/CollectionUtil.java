package cn.caijiajia.payment.util;

import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.Map;

/**
 * Created by LiLinZhi
 * Date: 17/9/28
 * Time: 下午12:19
 * Version: 1.0
 */
public class CollectionUtil {

    public static boolean isNotEmpty(Collection<?> collection) {
        return !CollectionUtils.isEmpty(collection);
    }

    public static boolean isEmpty(Collection<?> collection) {
        return CollectionUtils.isEmpty(collection);
    }

    /**
     * map 中所有 value 值为空
     * @param map
     * @return true：所有 value 值为空，false：至少有一个 value 值不为空
     */
    public static boolean mapAllValueIsNull(Map<Integer, String> map) {
        if (MapUtils.isEmpty(map)) {
            return true;
        }

        return map.values().stream().allMatch(value -> StringUtils.isBlank(value));
    }
}
