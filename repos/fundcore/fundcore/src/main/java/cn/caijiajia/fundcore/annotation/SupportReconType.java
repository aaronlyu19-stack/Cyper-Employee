package cn.caijiajia.fundcore.annotation;


import cn.caijiajia.fundcore.enums.ReconTypeEnum;

import java.lang.annotation.*;

/**
 * 支持对账类型枚举
 *
 * @Author wangjingyuan
 * @Date 2019-08-29 13:44
 * @Version 1.0
 **/
@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SupportReconType {

    /**
     * 支持的对账类型
     *
     * @return
     */
    ReconTypeEnum value();
}
