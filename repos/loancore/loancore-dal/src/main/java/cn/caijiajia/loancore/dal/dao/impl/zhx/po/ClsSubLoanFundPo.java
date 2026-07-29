package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Title: 对资子借据信息表
 * Description: 对资子借据信息表
 * Copyright: 数禾科技 Copyright(c) 2025-03-25
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_sub_loan_fund")
public class ClsSubLoanFundPo extends BasePo {

    /**
     * 借据编号
     */
    private String subBillNo;
    /**
     * 主借据编号
     */
    private String mainBillNo;
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 借据总期数
     */
    private Integer loanTerm;
    /**
     * 借据本金
     */
    private Integer loanPrin;
    /**
     * 借据状态
     */
    private String loanStatus;
    /**
     * 结清时间
     */
    private Date paidOutTime;
    /**
     * 主担保标识
     */
    private String mainGuaranteeCompany;
    /**
     * 担保公司
     */
    private String guaranteeCompanyCode;
    /**
     * 担保比例
     */
    private BigDecimal guaranteeRate;
    /**
     * 是否再担保
     */
    private String againGuarantee;
    /**
     * 再担保公司
     */
    private String againGuaranteeCompany;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 资产
     */
    private String assetId;
    /**
     * 资金方成本利率
     */
    private BigDecimal fundCostIntRate;
}
