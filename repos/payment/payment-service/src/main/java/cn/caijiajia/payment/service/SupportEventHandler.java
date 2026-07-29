package cn.caijiajia.payment.service;

import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 支持的 event handler 类型
 */
@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SupportEventHandler {

    EventHandlerTypeEnum value();

}
