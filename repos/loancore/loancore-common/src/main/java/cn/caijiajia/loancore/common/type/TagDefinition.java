package cn.caijiajia.loancore.common.type;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 标签定义
 * @description: TagDefinition
 * @author: zfl
 * @create: 2025-08-20 17:22
 **/

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface  TagDefinition {

    /**
     * 标签分组
     * @return 标签分组
     */
    TagKind tagKind();

    /**
     * 标签类型
     * @return 标签类型
     */
    TagFiledName tagFiledName();
}
