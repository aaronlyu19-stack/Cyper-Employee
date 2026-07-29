package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

/**
 * @author zfl
 * @date 2025/3/8 12:00
 */

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 信贷账户表
 * Description: 信贷账户表
 * Copyright: 数禾科技 Copyright(c) 2025-03-08
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "account")
public class AccountPo extends BasePo{

    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 客户编号
     */
    private String customerNo;
    /**
     * 账户节点编号
     */
    private String accountType;
    /**
     * 信贷账户号
     */
    private String accountNo;
    /**
     * 账户状态，状态枚举值：正常、冻结、失效、销户；（目前仅正常，其余暂无场景）
     */
    private String accountStatus;
    /**
     * 开户日期
     */
    private Date openDate;
    /**
     * 失效日期
     */
    private Date expireDate;
    /**
     * 冻结日期
     */
    private Date frozenDate;
    /**
     * 解冻日期
     */
    private Date unfrozenDate;
    /**
     * 销户日期
     */
    private Date cancellationDate;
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
     * 账单日
     */
    private Integer stmtDay;
    /**
     * 还款日
     */
    private Integer pmtDay;
    /**
     * 默认分期期数
     */
    private Integer defaultTerm;
    /**
     * 在贷本金
     */
    private Integer loanPrincipal;
}
