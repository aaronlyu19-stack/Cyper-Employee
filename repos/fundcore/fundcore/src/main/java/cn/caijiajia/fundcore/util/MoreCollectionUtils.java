package cn.caijiajia.fundcore.util;

import com.aliyun.openservices.shade.org.apache.commons.lang3.ArrayUtils;
import lombok.experimental.UtilityClass;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Iterator;
import java.util.List;

/**
 * Created by huangshimin on 2024/1/24.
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

