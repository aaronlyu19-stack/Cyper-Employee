package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.annotation;

import java.lang.annotation.*;

/**
 * 模板code匹配
 *
 * @Author wangjingyuan
 * @Date 2019-09-25 11:19
 * @Version 1.0
 **/
@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ESignTemplateCode {

    /**
     * 支持的ESign模板code
     *
     * @return
     */
    String[] value() default "";
}
