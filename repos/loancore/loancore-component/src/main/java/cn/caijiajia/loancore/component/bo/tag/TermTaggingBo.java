package cn.caijiajia.loancore.component.bo.tag;

import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

/**
 * 期供标签对象
 * @description: TermTaggingBo
 * @author: zfl
 * @create: 2025-08-20 16:56
 **/

@Getter
@Setter
@ToString
public class TermTaggingBo {
    /**
     * 期供ID
     */
    private String termId;

    /**
     * 标签分组
     */
    private TagKind tagKind;
    /**
     * 标签类型
     */
    private TagType tagType;
    /**
     * 打标时间
     */
    private Date tagTime;
    /**
     * 标签内容
     */
    private String tagContent;

    /**
     * 校验期供打标对象
     */
    public void checkTermTaggingBo() {
        ExceptionUtils.checkArgument(StringUtils.isNotEmpty(termId), "termId不能为空");
        ExceptionUtils.checkArgument(tagKind != null, "tagKind不能为空");
        ExceptionUtils.checkArgument(tagType != null, "tagType不能为空");
        ExceptionUtils.checkArgument(tagTime != null, "tagTime不能为空");
    }
}
