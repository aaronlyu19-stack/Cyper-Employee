package cn.caijiajia.loancore.common.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 借据分期标签
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class TermTagDTO {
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
    private String processTagType;

    /**
     * 过程标打标时间
     */
    private Date processTagTime;

    /**
     * 过程表内容
     */
    private String processTagContent;

    /**
     * 处理标类型
     */
    private String handleTagType;

    /**
     * 处理标打标时间
     */
    private Date handleTagTime;

    /**
     * 处理标内容
     */
    private String handleTagContent;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 出让后结清时间
     */
    private Date soldPayoffTime;

    /**
     * 是否出让后结清
     */
    private String soldPayoff;
}
