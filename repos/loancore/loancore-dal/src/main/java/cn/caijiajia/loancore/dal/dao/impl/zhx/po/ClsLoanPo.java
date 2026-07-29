package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Title: 对客借据信息表
 * Description: 对客借据信息表
 * Copyright: 数禾科技 Copyright(c) 2025-03-25
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "cls_loan")
public class ClsLoanPo extends BasePo {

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
     * 借款账户编号
     */
    private String accountNo;
    /**
     * 客户唯一标识
     */
    private String uid;
    /**
     * 客户编号
     */
    private String customerNo;
    /**
     * 外部业务订单号
     */
    private String exBizOrderId;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 子产品代码
     */
    private String productSubCd;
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
     * 还款方式
     */
    private String repayMethod;
    /**
     * 放款日期（起息日）
     */
    private Date withdrawDate;
    /**
     * 借据状态
     */
    private String loanStatus;
    /**
     * 借据状态历史
     */
    private String loanStatusHst;
    /**
     * 结清时间
     */
    private Date paidOutTime;
    /**
     * 结清类型
     */
    private String paidOutType;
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
     * 客户风险定价
     */
    private BigDecimal riskIntRate;
    /**
     * 优惠券信息
     */
    private String coupInfo;
    /**
     * 资金方成本利率(保费切线)
     */
    private BigDecimal fundCostIntRate;
    /**
     * 已还本金
     */
    private int paidPrin;
    /**
     * 已还利息
     */
    private int paidInt;
    /**
     * 已还罚息
     */
    private int paidPen;
    /**
     * 已还担保费
     */
    private int paidGuaranteeFee;
    /**
     * 已还提前结清手续费
     */
    private int paidPreFee;
    /**
     * 已还金额
     */
    private int paidAmt;
    /**
     * 提前结清减免金额
     */
    private int settWavAmt;
    /**
     * 当次实际退款金额
     */
    private int currRefundAmt;
    /**
     * 累计应退款金额
     */
    private int schRefundAmt;
    /**
     * 累计实退金额
     */
    private int totRefundAmt;
    /**
     * 累计补偿退款金额
     */
    private int totCompensateRefund;
    /**
     * 溢缴款
     */
    private int depositBal;
    /**
     * 逾期阶段
     */
    private String overDueStage;
    /**
     * 日终逾期阶段
     */
    private String cutOverDueStage;
    /**
     * 逾期天数
     */
    private int overdueDays;
    /**
     * 担保费
     */
    private int guaranteeFee;
    /**
     * 当前期数
     */
    private int termNo;
    /**
     * 还清期数
     */
    private int paidOutTermNo;
    /**
     * 上个计提日期
     */
    private Date lastAcctingDate;
    /**
     * 业务日期
     */
    private Date setupDate;
    /**
     * 退货金额
     */
    private int returnAmt;
    /**
     * 退货笔数
     */
    private int returnCnt;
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
     * 全部退货标识
     */
    private String fullRefundInd;
    /**
     * 未还总金额
     */
    private int unpaidAmt;
    /**
     * 上次结息时间
     */
    private Date lastSettleDate;
    /**
     * 上次结息后还利息
     */
    private Integer lastSettlePaidInt;
    /**
     * 上次结息后还担保费
     */
    private Integer lastSettlePaidGuarFee;
    /**
     * 子成分字段类型，多个子成分逗号隔开:GUARANTEE_FEE(担保费)
     */
    private String subComponentType;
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
     * 业务类型
     */
    private String businessType;

}
