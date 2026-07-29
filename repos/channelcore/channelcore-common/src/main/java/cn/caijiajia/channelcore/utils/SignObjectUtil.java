package cn.caijiajia.channelcore.utils;

import cn.caijiajia.channelcore.annotation.Signable;
import com.google.common.collect.Sets;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * 签名属性工具类
 *
 * @author toyz
 */
public class SignObjectUtil {

    /**
     * 获取对象需要进行签名的属性
     *
     * @param clazz
     * @return
     */
    public static Set<String> getNeedSignFields(Class clazz) {
        if (clazz == null) {
            return null;
        }
        Set<String> signField = Sets.newHashSet();
        Field[] declaredFields = clazz.getDeclaredFields();
        for (Field field : declaredFields) {
            String fieldName = field.getName();
            Annotation signAble = field.getAnnotation(Signable.class);
            if (signAble != null) {
                signField.add(fieldName);
            }
        }
        Class superClass = clazz.getSuperclass();
        if (Object.class.equals(superClass)) {
            return signField;
        }
        signField.addAll(getNeedSignFields(superClass));
        return signField;
    }

}
