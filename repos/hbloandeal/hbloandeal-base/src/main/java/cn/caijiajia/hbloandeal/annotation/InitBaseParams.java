package cn.caijiajia.hbloandeal.annotation;

import java.lang.annotation.*;

/**
 * InitBaseParams - 初始化入参中的基础参数；
 *
 * @author: huang_jiangling
 * @date: 2019/11/13
 **/
@Target({ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface InitBaseParams {
}
