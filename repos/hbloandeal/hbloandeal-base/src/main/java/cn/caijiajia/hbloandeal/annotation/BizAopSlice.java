package cn.caijiajia.hbloandeal.annotation;

import cn.caijiajia.hbloandeal.aspect.BizScenario;

import java.lang.annotation.*;

/**
 * 业务切面
 * Created by Terry on 2019/10/28.
 */
@Target({ElementType.PARAMETER, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface BizAopSlice {
    BizScenario scenario();
}
