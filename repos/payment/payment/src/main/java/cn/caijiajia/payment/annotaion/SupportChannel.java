package cn.caijiajia.payment.annotaion;

import cn.caijiajia.payment.common.constant.PayChannelEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 支持资方
 */
@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SupportChannel {

    PayChannelEnum value();

    /**
     * 支持的渠道到方列表
     *
     * @return
     */
    PayChannelEnum[] supportChannels() default {};
}
