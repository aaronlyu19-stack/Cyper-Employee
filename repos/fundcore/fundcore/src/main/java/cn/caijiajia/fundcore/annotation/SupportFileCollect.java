package cn.caijiajia.fundcore.annotation;

import java.lang.annotation.*;

@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SupportFileCollect {

    /**
     * 支持的类型
     *
     * @return
     */
    String support() default "";
}
