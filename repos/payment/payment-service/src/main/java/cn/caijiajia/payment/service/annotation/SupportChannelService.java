package cn.caijiajia.payment.service.annotation;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;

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
public @interface SupportChannelService {

    ThirdPartyChannel thirdPartyChannel();

    ThirdPartyChannel realChannel();

}
