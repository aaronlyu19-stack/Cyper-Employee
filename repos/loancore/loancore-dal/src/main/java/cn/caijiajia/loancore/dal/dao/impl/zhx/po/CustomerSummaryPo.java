package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 客户统计表
 * Description: 客户统计表
 * Copyright: 数禾科技 Copyright(c) 2025-03-08
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "customer_summary")
public class CustomerSummaryPo extends BasePo{
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 客户编号
     */
    private String customerNo;
    /**
     * 逾期阶段
     */
    private String overdueStage;
    /**
     * 历史最大逾期阶段
     */
    private String hstMaxOverdueStage;
    /**
     * 逾期天数
     */
    private Integer overdueDays;
    /**
     * 历史最大逾期天数
     */
    private Integer hstMaxOverdueDays;
    /**
     * 在贷本金
     */
    private Integer loanPrincipal;
}
