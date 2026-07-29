package cn.caijiajia.fundcore.annotation;

import cn.caijiajia.loanutil.enums.BankEnum;

import java.lang.annotation.*;

/**
 * 支持资方
 */
@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SupportBank {

    BankEnum value();

    String cutLineMode() default "";

    /**
     * 支持的资方列表
     *
     * @return
     */
    BankEnum[] supportBanks() default {};
}
