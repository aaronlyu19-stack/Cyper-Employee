package cn.caijiajia.fundcore.service.fundcore.filetransform.extactor;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ExtractorRegister {
    String value() ;
}
