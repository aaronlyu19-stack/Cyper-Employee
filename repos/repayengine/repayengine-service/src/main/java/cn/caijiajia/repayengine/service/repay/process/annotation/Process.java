package cn.caijiajia.repayengine.service.repay.process.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface Process {

    /**
     * beanName
     * NotNull
     */
    String value() ;

}