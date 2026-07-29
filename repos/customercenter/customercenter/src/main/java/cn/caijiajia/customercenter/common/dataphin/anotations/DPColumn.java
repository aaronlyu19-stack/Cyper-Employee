package cn.caijiajia.customercenter.common.dataphin.anotations;

import cn.caijiajia.customercenter.common.dataphin.interfaces.DPIFiledValueErrorProcess;
import cn.caijiajia.customercenter.common.dataphin.interfaces.impl.DefaultNullProcess;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * dp对应的列属性
 *
 * @author 付晓飞
 * @date 2023/2/23 2:44 下午
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface DPColumn {

    /**
     * 列名
     */
    String column();

    /**
     * 注释
     */
    String comment() default "";

    /**
     * 类型
     */
    Class type() default String.class;

    /**
     * 异常值处理器
     */
    Class<? extends DPIFiledValueErrorProcess> errorProcess() default DefaultNullProcess.class;

}
