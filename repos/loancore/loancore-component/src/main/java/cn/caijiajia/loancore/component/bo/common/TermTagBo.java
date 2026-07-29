package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.type.TagDefinition;
import cn.caijiajia.loancore.common.type.TagFiledName;
import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import lombok.*;

import java.util.Date;

/**
 * 期供标签
 */
@Getter
@Setter
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TermTagBo {
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 借据期供编号
     */
    private String termId;
    /**
     * 借据号
     */
    private String billNo;
    /**
     * 过程标类型
     */
    @TagDefinition(tagKind = TagKind.P, tagFiledName = TagFiledName.TAG_TYPE)
    private TagType processTagType;
    /**
     * 过程标打标时间
     */
    @TagDefinition(tagKind = TagKind.P, tagFiledName = TagFiledName.TAG_TIME)
    private Date processTagTime;
    /**
     * 过程标打标上下文
     */
    @TagDefinition(tagKind = TagKind.P, tagFiledName = TagFiledName.TAG_CONTENT)
    private String processTagContent;
    /**
     * 处置标类型
     */
    @TagDefinition(tagKind = TagKind.H, tagFiledName = TagFiledName.TAG_TYPE)
    private TagType handleTagType;
    /**
     * 过程标类型
     */
    @TagDefinition(tagKind = TagKind.H, tagFiledName = TagFiledName.TAG_TIME)
    private Date handleTagTime;
    @TagDefinition(tagKind = TagKind.H, tagFiledName = TagFiledName.TAG_CONTENT)
    private String handleTagContent;
    /**
     * 获取标类型
     */
    @TagDefinition(tagKind = TagKind.O, tagFiledName = TagFiledName.TAG_TYPE)
    private TagType obtainedTagType;
    @TagDefinition(tagKind = TagKind.O, tagFiledName = TagFiledName.TAG_TIME)
    private Date obtainedTagTime;
    @TagDefinition(tagKind = TagKind.O, tagFiledName = TagFiledName.TAG_CONTENT)
    private String obtainedTagContent;
    /**
     * 核销标类型
     */
    @TagDefinition(tagKind = TagKind.W, tagFiledName = TagFiledName.TAG_TYPE)
    private TagType writeOffTagType;
    @TagDefinition(tagKind = TagKind.W, tagFiledName = TagFiledName.TAG_TIME)
    private Date writeOffTagTime;
    @TagDefinition(tagKind = TagKind.W, tagFiledName = TagFiledName.TAG_CONTENT)
    private String writeOffTagContent;
}
