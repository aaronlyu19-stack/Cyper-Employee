package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 期供资产打标表
 * Description: 期供资产打标表
 * Copyright: 数禾科技 Copyright(c) 2025-03-29
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_term_tag")
public class ClsTermTagPo extends BasePo{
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
     * 获取标类型
     */
    private String obtainedTagType;
    /**
     * 获取标打标时间
     */
    private Date obtainedTagTime;
    /**
     * 获取标内容
     */
    private String obtainedTagContent;
}
