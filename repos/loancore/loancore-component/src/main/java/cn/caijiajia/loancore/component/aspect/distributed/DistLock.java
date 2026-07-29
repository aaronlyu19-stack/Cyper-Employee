package cn.caijiajia.loancore.component.aspect.distributed;

import java.lang.annotation.*;

/**
 * <pre>
 * 分布式锁
 * </pre>
 *
 * @author wangtaotao
 * @date 2020/10/22
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface DistLock {

    /**
     * 锁定的资源的键固定前缀
     * @return
     */
    String lockKeyPreFix();
    /**
     * 锁定的资源的键
     * @return
     */
    String[] lockKey();

    /**
     * 获取锁等待时间（以秒为单位）
     * @return
     */
    long waitTime() default 15;
    /**
     * 锁定保持时间（以秒为单位）
     * @return
     */
    long leaseTime() default 30;


}
