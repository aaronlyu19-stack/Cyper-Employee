package cn.sunline.cls.base.facility.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.cglib.beans.BeanCopier;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;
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

    public static <T> T depthCopy(Object src, Class<T> entity) {
        return JSON.parseObject(JSON.toJSONString(src), entity);
    }

    public static <T> List<T> listDepthCopy(Object source, Class<T> entity) {
        String data = JSON.toJSONString(source);
        return JSONArray.parseArray(data, entity);
    }

    /**
     * 复制属性值，将源对象非空的属性值复制到对应的目标对象属性中
     * @param target 目标对象
     * @param source 源对象
     */
    public static void copyNewProperties(Object target, Object source) {

        Class<?> targetClazz = target.getClass();
        Class<?> sourceClazz = source.getClass();
        Field[] sourceFiles = sourceClazz.getDeclaredFields();
        for(int i = 0; i < sourceFiles.length; i++){
            String fieldName = sourceFiles[i].getName();
            try {
                Field targetField = targetClazz.getDeclaredField(fieldName);
                //判断目标对象和源对象同名属性的类型是否相同
                if(targetField.getType() == sourceFiles[i].getType()){
                    //由属性名字得到对应get和set方法的名字
                    String setMethodName = "set"+fieldName.substring(0,1).toUpperCase()+fieldName.substring(1);
                    String getMethodName = "get"+fieldName.substring(0,1).toUpperCase()+fieldName.substring(1);
                    //调用source对象的getMethod方法
                    Method getMethod = sourceClazz.getDeclaredMethod(getMethodName);
                    Object value = getMethod.invoke(source);
                    //判断源对象的属性值是否非空
                    if(null == value || "".equals(value.toString().trim())){
                        continue;
                    }
                    //调用目标对象的setMethod方法
                    Method setMethod = targetClazz.getDeclaredMethod(setMethodName, sourceFiles[i].getType());
                    setMethod.invoke(target, value);
                }else{
                    throw new NoSuchFieldException("同名属性类型不匹配");
                }
            } catch (Exception e) {
                continue;
            }
        }
    }

}
