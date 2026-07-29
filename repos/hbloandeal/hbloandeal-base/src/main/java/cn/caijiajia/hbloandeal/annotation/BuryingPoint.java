package cn.caijiajia.hbloandeal.annotation;

import cn.caijiajia.hbloandeal.common.enums.UserLendBehaviorStepEnum;

import java.lang.annotation.*;

/**
 * 强度协议
 *
 * @author chenxinxin
 * @create: 2019-10-16 10:38
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(value = {ElementType.METHOD})
public @interface BuryingPoint {
    UserLendBehaviorStepEnum type();
}
