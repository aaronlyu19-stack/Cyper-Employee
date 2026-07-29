package cn.caijiajia.fundcore.aspect.retry;

import java.lang.annotation.*;

/**
 * @author MJC
 * @create 2021/8/18
 * @desc 重试信号
 **/
@Documented
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RetrySign {

    int size() default 3;
}
