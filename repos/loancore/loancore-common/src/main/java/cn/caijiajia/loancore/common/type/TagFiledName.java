package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;

/**
 * 标签字段名称
 * @description: TagFiledName
 * @author: zfl
 * @create: 2025-08-20 17:26
 **/

@AllArgsConstructor
public enum TagFiledName {
    TAG_TYPE("标签类型"),
    TAG_TIME("打标时间"),
    TAG_CONTENT("打标上下文");
    private final String name;
}
