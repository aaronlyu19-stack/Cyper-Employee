package cn.caijiajia.fundcore.annotation;

import cn.caijiajia.fundcore.enums.BizSupportEnum;

import java.lang.annotation.*;

/**
 * 支持业务类型
 */
@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SupportBizEnum {

    /**
     * 支持的业务列表
     *
     * @return
     */
    BizSupportEnum[] supportBiz() default {};

}
