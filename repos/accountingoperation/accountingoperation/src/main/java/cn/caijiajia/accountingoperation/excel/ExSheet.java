package cn.caijiajia.accountingoperation.excel;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface ExSheet {
    String name() default "";
    int dataStart() default 1;
}
