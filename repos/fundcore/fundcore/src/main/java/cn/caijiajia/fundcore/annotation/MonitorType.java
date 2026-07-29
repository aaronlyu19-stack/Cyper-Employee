package cn.caijiajia.fundcore.annotation;

import cn.caijiajia.fundcore.enums.MonitorEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Created by huangshimin on 2019-12-20.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface MonitorType {

    MonitorEnum value();
}
