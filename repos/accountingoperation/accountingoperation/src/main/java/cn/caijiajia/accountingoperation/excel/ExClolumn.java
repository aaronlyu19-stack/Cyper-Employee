package cn.caijiajia.accountingoperation.excel;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface ExClolumn {
    int index() default 0;
}
