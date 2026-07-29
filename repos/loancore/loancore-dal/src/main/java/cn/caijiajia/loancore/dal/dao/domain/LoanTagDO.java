package cn.caijiajia.loancore.dal.dao.domain;

import cn.caijiajia.loancore.common.type.TagDefinition;
import cn.caijiajia.loancore.common.type.TagFiledName;
import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;


/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
public class LoanTagDO extends BaseDO {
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
