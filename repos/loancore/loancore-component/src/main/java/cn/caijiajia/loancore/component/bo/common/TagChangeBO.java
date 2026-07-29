package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import lombok.*;

/**
 * 标签变化 BO
 * @description: TagChangeBO
 * @author: zfl
 * @create: 2025-08-29 16:38
 **/
@Getter
@AllArgsConstructor
@Builder
@NoArgsConstructor
@Setter
public class TagChangeBO {

    /**
     * 标签分组
     */
    private TagKind tagKind;
    /**
     * 标签类型前值
     */
    private TagType preTagType;
    /**
     * 标签类型后值
     */
    private TagType postTagType;
}
