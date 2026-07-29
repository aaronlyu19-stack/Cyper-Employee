package cn.caijiajia.hbloandeal.annotation;


import java.lang.annotation.*;

/**
 * 借款5.0耗时埋点
 *
 * @author gyk
 * @date 2024/08/05 05:39 PM
 */
@Target({ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CostTimeAopSlice {
    String value() default "";
}
