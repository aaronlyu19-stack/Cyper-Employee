package cn.caijiajia.hbloandeal.annotation;

import cn.caijiajia.hbloandeal.aspect.PreLoanSliceType;

import java.lang.annotation.*;
/**
 *
 * @author: gyk
 * @describle: 预借款业务切面
 */
@Target({ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PreLoanAopSlice {
    PreLoanSliceType preLoanSliceType();
}
