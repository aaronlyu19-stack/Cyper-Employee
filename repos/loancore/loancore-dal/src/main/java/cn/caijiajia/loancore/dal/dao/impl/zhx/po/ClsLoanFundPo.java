package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Title: 资金借据信息表
 * Description: 资金借据信息表
 * Copyright: 数禾科技 Copyright(c) 2025-03-25
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_loan_fund")
public class ClsLoanFundPo extends BasePo {
    /**
     * 机构编号
     */
    private String org;
    /**
     * 借据编号
     */
    private String billNo;
    /**
     * 外部借据号
     */
    private String outBillNo;
    /**
     * 资方订单号
     */
    private String loanReceiptNo;
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 外部业务订单号
     */
    private String exBizOrderId;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 资产
     */
    private String assetId;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 借据总期数
     */
    private Integer loanTerm;
    /**
     * 借据本金
     */
    private Integer loanPrin;
    /**
     * 放款日期（起息日）
     */
    private Date withdrawDate;
    /**
     * 借据状态
     */
    private String loanStatus;
    /**
     * 结清日期
     */
    private Date paidOutTime;
    /**
     * 担保模式 ：INDEPENDENT（独立担保），UNION（联合担保）
     */
    private String guaranteeModel;
    /**
     * 担保编码：INDEPENDENT_RE,UNION_RE
     */
    private String guaranteeCode;
    /**
     * 担保公司
     */
    private String guaranteeCompanyCode;
    /**
     * 是否反担保
     */
    private String reverseGuarantee;
    /**
     * 反担保公司
     */
    private String reverseGuaranteeCompany;
    /**
     * 是否再担保
     */
    private String againGuarantee;
    /**
     * 再担保公司
     */
    private String againGuaranteeCompany;
    /**
     * 是否再反担保
     */
    private String againReverseGuarantee;
    /**
     * 再反担保公司
     */
    private String againReverseGuaranteeCompany;
    /**
     * 助贷主体
     */
    private String collaborativeEntity;
    /**
     * 资金方成本利率(保费切线)
     */
    private BigDecimal fundCostIntRate;
    /**
     * 真实资金方成本利率
     */
    private BigDecimal realFundCostIntRate;
    /**
     * 贷款用途
     */
    private String purpose;
    /**
     * 是否联合贷款
     */
    private String isJointLoan;
    /**
     * 五级分类
     */
    private String fiveTier;
    /**
     * 自动五级分类
     */
    private String fiveTierAuto;
    /**
     * 人工五级分类
     */
    private String fiveTierManual;
    /**
     * 借款卡id
     */
    private String bankCardId;
    /**
     * 还款方式参数
     */
    private String repayMethodParameterNo;
    /**
     * 账单日参数
     */
    private String stmtRepayDateParameterNo;
    /**
     * 还款日月末参数
     */
    private String mappingRepayDateParameterNo;
    /**
     * 调整还款日参数
     */
    private String adjustRepayDateParameterNo;
    /**
     * 保费参数
     */
    private String guaranteeParameterNo;
    /**
     * 双保费参数
     */
    private String doubleGuaranteeParameterNo;
    /**
     * 罚息参数
     */
    private String penParameterNo;
    /**
     * 利率参数
     */
    private String rateParameterNo;
    /**
     * 灵活还款参数
     */
    private String freeRepayParameterNo;
    /**
     * 结清类型
     */
    private String paidOutType;
    /**
     * 债转标记
     */
    private String debtTransferLabel;
    /**
     * 债转时间
     */
    private Date debtTransferDate;
    /**
     * 对客定价
     */
    private BigDecimal intRate;

}
