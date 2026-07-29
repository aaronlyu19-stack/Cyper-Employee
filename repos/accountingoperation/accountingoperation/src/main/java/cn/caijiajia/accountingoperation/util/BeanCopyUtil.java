package cn.caijiajia.accountingoperation.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.base.Preconditions;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.cglib.beans.BeanCopier;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author wuyichao
 */
@UtilityClass
public class BeanCopyUtil {

    private static final ConcurrentHashMap<Pair<? extends Class<?>, ? extends Class<?>>, BeanCopier> BEAN_COPIER_MAP = new ConcurrentHashMap<>();

    /**
     * 赋值 src 中同名、同类型的字段到 target 中，复制的字段必须要有 getter 和 setter
     * @param src src object
     * @param target target object
     * @return target object
     */
    public <T> T copy(Object src, T target) {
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
        return target;
    }

    public static <T> T depthCopy(Object src, Class<T> entity){
        return JSON.parseObject(JSON.toJSONString(src), entity);
    }

    public static <T> List<T> listDepthCopy(Object source, Class<T> entity){
        String data = JSON.toJSONString(source);
        return JSONArray.parseArray(data, entity);
    }

}
