package cn.caijiajia.customercenter.base.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/**
 * 渠道不转换标识
 *
 * @author 付晓飞
 * @date 2024/6/14 10:31 上午
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
public @interface ChannelNotConvert {
}
