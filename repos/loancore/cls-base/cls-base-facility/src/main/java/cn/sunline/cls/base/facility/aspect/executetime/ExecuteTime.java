package cn.sunline.cls.base.facility.aspect.executetime;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 方法执行时间注解
 * @author wangtaotao
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExecuteTime {

    /**
     * 执行方法名
     * @return
     */
    String name() default "";
    /**
     * 日志key
     * @return
     */
    String logKey() default "";
    /**
     * 日志说明
     * @return
     */
    String desc() default "";
}