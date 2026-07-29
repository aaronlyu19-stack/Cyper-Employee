package cn.caijiajia.channelcore.difference.tckj.util;

import cn.caijiajia.channelcore.difference.tckj.common.http.Signable;
import com.google.common.collect.Sets;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * 处理签名对象
 *
 * @author wangtaotao
 */
public class SignObjectUtil {

    /**
     * 获取对象需要进行签名的属性
     * 提取对象中@Signable注解的字段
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
