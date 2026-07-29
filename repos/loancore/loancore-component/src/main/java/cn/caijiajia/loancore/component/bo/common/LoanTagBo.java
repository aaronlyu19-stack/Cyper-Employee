package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.type.TagDefinition;
import cn.caijiajia.loancore.common.type.TagFiledName;
import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import lombok.*;

import java.util.Date;

/**
 * 借据标签
 * @description: LoanTagBo
 * @author: zfl
 * @create: 2025-08-21 10:30
 **/
@Getter
@Setter
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class LoanTagBo {
    private String uid;
    private String billNo;
    @TagDefinition(tagKind = TagKind.P, tagFiledName = TagFiledName.TAG_TYPE)
    private TagType processTagType;
    @TagDefinition(tagKind = TagKind.P, tagFiledName = TagFiledName.TAG_TIME)
    private Date processTagTime;
    @TagDefinition(tagKind = TagKind.P, tagFiledName = TagFiledName.TAG_CONTENT)
    private String processTagContent;
    @TagDefinition(tagKind = TagKind.H, tagFiledName = TagFiledName.TAG_TYPE)
    private TagType handleTagType;
    @TagDefinition(tagKind = TagKind.H, tagFiledName = TagFiledName.TAG_TIME)
    private Date handleTagTime;
    @TagDefinition(tagKind = TagKind.H, tagFiledName = TagFiledName.TAG_CONTENT)
    private String handleTagContent;
    @TagDefinition(tagKind = TagKind.W, tagFiledName = TagFiledName.TAG_TYPE)
    private TagType writeOffTagType;
    @TagDefinition(tagKind = TagKind.W, tagFiledName = TagFiledName.TAG_TIME)
    private Date writeOffTagTime;
    @TagDefinition(tagKind = TagKind.W, tagFiledName = TagFiledName.TAG_CONTENT)
    private String writeOffTagContent;
    /**
     * 获取标类型
     */
    @TagDefinition(tagKind = TagKind.O, tagFiledName = TagFiledName.TAG_TYPE)
    private TagType obtainedTagType;
    @TagDefinition(tagKind = TagKind.O, tagFiledName = TagFiledName.TAG_TIME)
    private Date obtainedTagTime;
    @TagDefinition(tagKind = TagKind.O, tagFiledName = TagFiledName.TAG_CONTENT)
    private String obtainedTagContent;
}
