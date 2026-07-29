package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 借据资产打标表
 * Description: 借据资产打标表
 * Copyright: 数禾科技 Copyright(c) 2025-03-26
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_loan_tag")
public class ClsLoanTagPo extends BasePo{
    /**
     * 用户id
     */
    private String uid;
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
