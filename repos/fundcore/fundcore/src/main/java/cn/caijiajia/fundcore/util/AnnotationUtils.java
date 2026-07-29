package cn.caijiajia.fundcore.util;

import lombok.extern.slf4j.Slf4j;

import java.lang.annotation.Annotation;

/**
 * @Author wangjingyuan
 * @Date 2019-06-14 10:11
 * @Version 1.0
 **/
@Slf4j
public abstract class AnnotationUtils {

    public static boolean isAnnotatedWith(Class<?> serviceName, Class<? extends Annotation> anno) {
        if (serviceName.isAnnotationPresent(anno)) {
            return true;
        } else {
//            log.warn("服务配置有误");
            return false;
        }
    }
}
