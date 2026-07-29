package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;

/**
 * Title: 上报借据信息
 * Description: 上报借据信息
 * Copyright: 数禾科技 Copyright(c) 2025-04-10
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "loan_report")
public class LoanReportPo extends BasePo{

    /**
     * 主借据编号
     */
    private String billNo;
    /**
     * 客户唯一标识
     */
    private String uid;
}
