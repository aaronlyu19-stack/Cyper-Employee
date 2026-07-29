package cn.caijiajia.lendengine.util;

import com.google.common.base.Preconditions;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.cglib.beans.BeanCopier;

import java.util.concurrent.ConcurrentHashMap;

public class BeanCopyUtil {

    private static final ConcurrentHashMap<Pair<? extends Class<?>, ? extends Class<?>>, BeanCopier> BEAN_COPIER_MAP = new ConcurrentHashMap<>();

    /* 赋值 src 中同名、同类型的字段到 target 中，复制的字段必须要有 getter 和 setter */
    public static void copy(Object src, Object target) {
        Preconditions.checkNotNull(src);
        Preconditions.checkNotNull(target);

        Pair<? extends Class<?>, ? extends Class<?>> keyPair = Pair.of(src.getClass(), target.getClass());

        BeanCopier beanCopier = BEAN_COPIER_MAP.get(keyPair);

        /* 不保证同一个类型的 beanCopier 只被创建一次，只是尽量少地减少创建 beanCopier 的 overhead */
        if (beanCopier == null) {
            beanCopier = BeanCopier.create(src.getClass(), target.getClass(), false);
            BEAN_COPIER_MAP.putIfAbsent(keyPair, beanCopier);
        }

        beanCopier.copy(src, target, null);
    }

}
