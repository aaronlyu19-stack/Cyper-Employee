package cn.caijiajia.fundcore.annotation;


import cn.caijiajia.fundcore.enums.FileGenTypeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
public @interface FileGenType {

    FileGenTypeEnum value() ;
}
