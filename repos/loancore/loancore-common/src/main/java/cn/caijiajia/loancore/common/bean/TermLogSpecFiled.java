package cn.caijiajia.loancore.common.bean;

import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.common.type.TagKind;
import cn.caijiajia.loancore.common.type.TagType;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * TermLogSpecFiled
 */
@Getter
@Setter
public class TermLogSpecFiled {
    private Integer amount;

    private RepaySceneEnum repayScene;

    private String payChannel;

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

}
