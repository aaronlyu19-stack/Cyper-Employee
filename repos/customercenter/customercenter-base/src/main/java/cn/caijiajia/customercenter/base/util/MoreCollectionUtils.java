package cn.caijiajia.customercenter.base.util;

import lombok.experimental.UtilityClass;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;

import java.util.Iterator;
import java.util.List;


/**
 * 针对集合的处理，通常都是先判空，再取第一个的逻辑较多，封装一个工具类，可直接通过这个获取第一个元素
 *
 * @author 黄士民
 * @date 2024/5/15 10:28
 */
@UtilityClass
public class MoreCollectionUtils {

    public static <T> T getFirst(final Iterable<T> iterable) {
        if (iterable == null) {
            return null;
        }
        Iterator<T> iterator = iterable.iterator();
        return iterator.hasNext() ? iterator.next() : null;
    }

    public static <T> T getFirst(final List<T> list) {
        return CollectionUtils.isEmpty(list) ? null : list.get(0);
    }

    public static <T> T getFirst(final T[] objects) {
        return ArrayUtils.isEmpty(objects) ? null : objects[0];
    }
}

