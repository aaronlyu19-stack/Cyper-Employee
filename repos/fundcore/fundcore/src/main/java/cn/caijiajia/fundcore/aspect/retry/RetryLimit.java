package cn.caijiajia.fundcore.aspect.retry;

import java.lang.annotation.*;

/**
 * 额度变更重试切面
 *
 * @Author wangjingyuan
 * @Date 2021/2/1 4:15 下午
 * @Version 1.0
 **/
@Documented
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RetryLimit {


}
