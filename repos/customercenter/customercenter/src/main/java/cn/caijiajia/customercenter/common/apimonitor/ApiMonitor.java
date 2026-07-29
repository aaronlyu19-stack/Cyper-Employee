package cn.caijiajia.customercenter.common.apimonitor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口监控
 *
 * @author 付晓飞
 * @date 2025/8/8 11:41
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiMonitor {

    /**
     * api的唯一标识
     *
     * @return  api唯一标识
     */
    String apiKey();

}
