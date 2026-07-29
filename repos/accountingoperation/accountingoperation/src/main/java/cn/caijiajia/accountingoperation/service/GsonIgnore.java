package cn.caijiajia.accountingoperation.service;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;

import java.lang.annotation.*;

/**
 * @Author: Xia Yu
 * @Description: gson序列化忽略字段注解和策略
 * @Date:Create: in 2024/4/9 10:29
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface GsonIgnore {


    public static class GsonAnnotationExclusionStrategy implements ExclusionStrategy {

        @Override
        public boolean shouldSkipClass(Class<?> clazz) {
            return clazz.getAnnotation(GsonIgnore.class) != null;
        }

        @Override
        public boolean shouldSkipField(FieldAttributes f) {
            return f.getAnnotation(GsonIgnore.class) != null;
        }
    }
}