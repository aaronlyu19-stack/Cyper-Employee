package cn.caijiajia.fundcore.service.fundcore.filetransform.executor;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ExecutorRegister {
    String value() ;
}
