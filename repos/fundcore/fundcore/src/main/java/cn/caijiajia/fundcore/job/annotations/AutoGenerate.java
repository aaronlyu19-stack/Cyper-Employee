package cn.caijiajia.fundcore.job.annotations;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
@Component
public @interface AutoGenerate {
    boolean autoDateSource() default false;
}
