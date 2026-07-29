package cn.caijiajia.hbloandeal.annotation;

/**
 * @author shehong
 * @date 2019/5/17
 */

import cn.caijiajia.hbloandeal.aspect.SliceType;

import java.lang.annotation.*;

/**
 *  自定义注解
 *  用于接口层面的切面逻辑
 *  SliceType 根据传入的不同类型进行不同的切面逻辑
 * @author shijiahui
 */
@Target({ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AopSlice {
    SliceType[] sliceType();
}
