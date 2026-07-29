package cn.caijiajia.fundcore.annotation;

import java.lang.annotation.*;

/**
 * Created by zhanghao on 2019/8/1.
 */
@Target({ElementType.FIELD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface ArrayMappingBean {
    String value() default "";

    int index() default 99999;
}
