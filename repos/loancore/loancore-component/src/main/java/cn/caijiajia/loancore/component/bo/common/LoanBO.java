package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.bean.JointSubLoanInfo;
import cn.caijiajia.loancore.common.type.GuaranteeModelEnum;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanStatus;
import cn.caijiajia.loancore.component.bo.lend.CouponBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/18 2:50 PM
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LoanBO {

    /**
     * 放款入账流水号
     */
    private String exBizOrderId;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 客户号
     */
    private String customerNo;
    /**
     * 信贷账户号
     */
    private String loanAcctNo;
    /**
     * 信贷账户还款日
     */
    private Integer repaymentDay;
    /**
     * 逾期状态
     */
    private String overDueStage;
    /**
     * 日切逾期状态
     */
    private String cutOverDueStage;
    /**
     * 信贷账户账单日
     */
    private Integer stmtDay;
    /**
     * 借据号
     */
    private String billNo;
    /**
     * 主借据号(若有）
     */
    private String mainBillNo;
    /**
     * 外部平台借据号
     */
    private String outBillNo;
    /**
     * 资金借据号
     */
    private String fundBillNo;
    /**
     * 订单状态
     */
    private LoanStatus loanStatus;
    /**
     * 借款时间
     */
    private LocalDate lendDate;
    /**
     * 放款成功日期
     */
    private LocalDate withdrawDate;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 资产
     */
    private String assetId;
    /**
     * 是否联合贷
     */
    private Indicator isJointLoan;
    /**
     * 贷款产品代码
     */
    private String productCd;
    /**
     * 借款卡ID
     */
    private String bankCardId;
    /**
     * 贷款期数
     */
    private Integer loanTerm;
    /**
     * 放款金额
     */
    private Integer withdrawAmt;
    /**
     * 外部订单类型
     */
    private String extOrderType;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 还款方式
     */
    private String repayMethod;
    /**
     * 外部回灌的首期还款日
     */
    private LocalDate rechargeFirstTermDueDate;
    /**
     * 客户风险定价(从pricing获取)
     */
    private BigDecimal riskIntRate;
    /**
     * 外部综合费率（合作方传入的客户综合成本费率）
     */
    private BigDecimal externalComprehensiveRate;
    /**
     * 订单利率(通过客户定价计算)
     */
    private BigDecimal interestRate;
    /**
     * 担保公司
     */
    private String guaranteeCompany;
    /**
     * 子担保公司
     */
    private String subGuaranteeCompany;
    /**
     * 借款用途
     */
    private String lendPurpose;
    /**
     * 是否为联合贷款
     */
    private Indicator jointLoan;
    /**
     * 资金方利率(保费切线，账务配置)
     */
    private BigDecimal fundCostIntRate;
    /**
     * 资金成本（影响清结算核算资金配置）
     */
    private BigDecimal realFundCostIntRate;
    /**
     * 是否是灵活还款
     */
    private Indicator freeRepay;
    /**
     * 放款周期
     */
    private Integer cycleIntervalValue;
    /**
     * 优惠券信息对象
     */
    private CouponBO coupon;

    /**
     * 外部回灌还款计划
     */
    private List<TermRechargeBO> termRechargeList;

    /**
     * 计息日期
     */
    private LocalDate interestDate;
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
     * 助贷主体
     */
    private String collaborativeEntity;
    /**
     * 联合贷子借据信息
     */
    private List<JointSubLoanInfo> jointSubLoanInfoList;
    /**
     * 担保模式 ：INDEPENDENT（独立担保），UNION（联合担保）
     */
    private GuaranteeModelEnum guaranteeModel;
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
    private Indicator reverseGuarantee;
    /**
     * 反担保公司
     */
    private String reverseGuaranteeCompany;
    /**
     * 是否再担保
     */
    private Indicator againGuarantee;
    /**
     * 再担保公司
     */
    private String againGuaranteeCompany;

    /**
     * 上次计提日期
     */
    private LocalDate lastAcctingDate;
}
