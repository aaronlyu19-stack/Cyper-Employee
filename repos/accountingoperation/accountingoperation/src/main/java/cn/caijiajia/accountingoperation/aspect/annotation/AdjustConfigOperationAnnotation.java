package cn.caijiajia.accountingoperation.aspect.annotation;

import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationModuleEnum;
import cn.caijiajia.accountingoperation.aspect.enums.AdjustConfigOperationTypeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 调账规则配置操作注解
 * create by fuxiaofei
 * at 2021/9/10 11:03 上午
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AdjustConfigOperationAnnotation {

    /**
     * 模块名称
     */
    AdjustConfigOperationModuleEnum module();

    /**
     * 操作类型
     */
    AdjustConfigOperationTypeEnum type() default AdjustConfigOperationTypeEnum.UPDATE_OR_CREATE;

}
