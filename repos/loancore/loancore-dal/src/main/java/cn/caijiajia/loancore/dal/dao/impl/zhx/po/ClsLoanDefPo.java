package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.Table;
import java.math.BigDecimal;

/**
 * <pre>
 * 借据定义表
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
@Table(name = "cls_loan_def")
public class ClsLoanDefPo extends BasePo {
    /**
     * 机构编号
     */
    private String org;
    /**
     * 外部业务订单号
     */
    private String exBizOrderId;
    /**
     * 客户编号
     */
    private String custId;
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 借款账户编号
     */
    private String loanAcctNo;
    /**
     * 借据编号
     */
    private String billNo;
    /**
     * 贷款登记编号
     */
    private String loanRegId;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 子产品代码
     */
    private String productSubCd;
    /**
     * 贷款期数
     */
    private int loanTerm;
    /**
     * 周期间隔
     */
    private int cycleInterval;
    /**
     * 提款金额
     */
    private int withdrawAmt;
    /**
     * 还款方式
     */
    private String repayMethod;
    /**
     * 基准利率单位
     */
    private String intRatePeriod;
    /**
     * 协议利率
     */
    private BigDecimal intRate;
    /**
     * 罚息计息基数
     */
    private String penRadix;
    /**
     * 罚息利率单位
     */
    private String penRatePeriod;
    /**
     * 罚息利率
     */
    private BigDecimal penRate;
    /**
     * 复利利率单位
     */
    private String compRatePeriod;
    /**
     * 复利利率
     */
    private BigDecimal compRate;
    /**
     * 是否联合贷款
     */
    private String isJointLoan;
    /**
     * 贷款用途
     */
    private String purpose;
    /**
     * 客户风险定价
     */
    private BigDecimal riskIntRate;
    /**
     * 资金方成本利率
     */
    private BigDecimal fundCostIntRate;

}
