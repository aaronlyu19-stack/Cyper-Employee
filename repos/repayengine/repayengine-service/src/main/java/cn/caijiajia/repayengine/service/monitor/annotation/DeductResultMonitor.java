package cn.caijiajia.repayengine.service.monitor.annotation;

import java.lang.annotation.*;

/**
 * 扣款结果监控
 *
 * @author limingliang
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DeductResultMonitor {
}
