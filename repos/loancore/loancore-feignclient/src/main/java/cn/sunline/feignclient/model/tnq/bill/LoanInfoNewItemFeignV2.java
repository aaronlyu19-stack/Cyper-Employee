package cn.sunline.feignclient.model.tnq.bill;

import cn.caijiajia.feecalculator.common.bo.config.LendConfigs;
import cn.caijiajia.feecalculator.common.bo.config.PenaltyConfigs;
import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.CalculatorVersionEnum;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.enums.LoanType;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.feignclient.model.tnq.LoanTermNegotiateItemFeign;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;


/**
 * 借据信息
 *
 * @author wangtaotao
 * 2021年8月17日
 */
@ApiModel("借据信息响应对象")
public class LoanInfoNewItemFeignV2 implements Serializable {
    private static final long serialVersionUID = -8225576735173662825L;

    /**
     * 客户编号
     */
    @ApiModelProperty(value = "客户编号")
    @JsonProperty
    private String uid;

    /**
     * 借据编号
     */
    @ApiModelProperty(value = "借据编号")
    @JsonProperty
    private String billNo;
    /**
     * 客户借款号
     */
    @ApiModelProperty(value = "客户借款号")
    @JsonProperty
    private String cusOrderNo;
    /**
     * 外部业务订单号
     */
    @ApiModelProperty(value = "外部业务订单号")
    @JsonProperty
    private String exBizOrderId;
    /**
     * 产品组代码
     */
    @ApiModelProperty(value = "产品组代码")
    @JsonProperty
    private String productGroupCd;
    /**
     * 产品代码
     */
    @ApiModelProperty(value = "产品代码")
    @JsonProperty
    private String productCd;
    /**
     * 产品名称
     */
    @ApiModelProperty(value = "产品名称")
    @JsonProperty
    private String productName;
    /**
     * 子产品代码
     */
    @ApiModelProperty(value = "子产品代码")
    @JsonProperty
    private String productSubCd;
    /**
     * 资方
     */
    @ApiModelProperty(value = "资方")
    @JsonProperty
    private String bank;
    /**
     * 放款机构
     */
    @ApiModelProperty(value = "放款机构")
    @JsonProperty
    private String lendFundCode;
    /**
     * 资金包
     */
    @ApiModelProperty(value = "资金包")
    @JsonProperty
    private String assetId;
    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型")
    @JsonProperty
    private String businessType;
    /**
     * 借款卡ID
     */
    @ApiModelProperty(value = "借款卡ID")
    @JsonProperty
    private String bankCardId;

    /**
     * 贷款期数
     */
    @ApiModelProperty(value = "贷款期数")
    @JsonProperty
    private Integer loanTerm;
    /**
     * 贷款本金
     */
    @ApiModelProperty(value = "贷款本金")
    @JsonProperty
    private Integer loanPrin;
    /**
     * 未到期本金
     */
    @ApiModelProperty(value = "未到期本金")
    @JsonProperty
    private Integer xfrOutPrin;
    /**
     * 还款方式
     */
    @ApiModelProperty(value = "还款方式 AP|等额本金 AI|等额本息 XF|等本等费 IF|先息后本 OT|一次性还本付息")
    @JsonProperty
    private RepayMethod repayMethod;
    /**
     * 提款金额
     */
    @ApiModelProperty(value = "提款金额")
    @JsonProperty
    private Integer withdrawAmt;
    /**
     * 提取日期
     */
    @ApiModelProperty(value = "提取日期")
    @JsonProperty
    private Date withdrawDate;
    /**
     * 当前期数
     */
    @ApiModelProperty(value = "当前期数")
    @JsonProperty
    private Integer termNo;
    /**
     * 贷款状态
     */
    @ApiModelProperty(value = "贷款状态 N|正常 O|已逾期 C|代偿结清 T|已终止 W|已核销 S|已结清 R|撤单退汇 I|补息退汇 E|资金已出让 A|退货结清")
    @JsonProperty
    private String loanStatus;
    /**
     * 逾期状态(M0-M7)
     */
    @ApiModelProperty(value = "逾期状态(M0-M7)")
    @JsonProperty
    private String exceedStatus;
    /**
     * 当前余额
     */
    @ApiModelProperty(value = "当前余额")
    @JsonProperty
    private Integer currBal;
    /**
     * 未还款金额
     */
    @ApiModelProperty(value = "未还款金额")
    @JsonProperty
    private Integer unpaidAmt;
    /**
     * 溢缴款余额
     */
    @ApiModelProperty(value = "溢缴款余额")
    @JsonProperty
    private Integer depositBal;

    /**
     * 提前结清减免金额
     */
    @ApiModelProperty(value = "提前结清减免金额")
    @JsonProperty
    private Integer settleReduceAmount;
    /**
     * 下个结息日期
     */
    @ApiModelProperty(value = "下个结息日期")
    @JsonProperty
    private Date nextCycleDate;
    /**
     * 上次扣款时间
     */
    @ApiModelProperty(value = "上次扣款时间")
    @JsonProperty
    private Date lastPaidDate;
    /**
     * 订单结清时间
     */
    @ApiModelProperty(value = "订单结清时间")
    @JsonProperty
    private Date paidOutDate;

    /**
     * 日终逾期阶段
     */
    @ApiModelProperty(value = "日终逾期阶段")
    @JsonProperty
    private String cutOverDueStage;

    /**
     * 逾期日期
     */
    @ApiModelProperty(value = "逾期日期")
    @JsonProperty
    private Date overDueDate;
    /**
     * 逾期期数
     */
    @ApiModelProperty(value = "逾期期数")
    @JsonProperty
    private Integer overDueTerm;
    /**
     * 逾期天数
     */
    @ApiModelProperty(value = "逾期天数")
    @JsonProperty
    private Integer overDueDays;
    /**
     * 停息停费天数
     */
    @ApiModelProperty(value = "停息停费天数")
    @JsonProperty
    private Integer penStopDays;
    /**
     * 逾期本金
     */
    @ApiModelProperty(value = "逾期本金")
    @JsonProperty
    private Integer overDuePrin;
    /**
     * 逾期利息
     */
    @ApiModelProperty(value = "逾期利息")
    @JsonProperty
    private Integer overDueInt;
    /**
     * 逾期担保费
     */
    @ApiModelProperty(value = "逾期担保费")
    @JsonProperty
    private Integer overDueGuranteeFee;
    /**
     * 逾期罚息
     */
    @ApiModelProperty(value = "逾期罚息")
    @JsonProperty
    private Integer overDuePen;
    /**
     * 逾期罚金
     */
    @ApiModelProperty(value = "逾期罚金")
    @JsonProperty
    private Integer overDueMulctFee;
    /**
     * 逾期滞纳金
     */
    @ApiModelProperty(value = "逾期滞纳金")
    @JsonProperty
    private Integer overDueLateFee;
    /**
     * 逾期手续费
     */
    @ApiModelProperty(value = "逾期手续费")
    @JsonProperty
    private Integer overDueTxnFee;
    /**
     * 逾期服务费
     */
    @ApiModelProperty(value = "逾期服务费")
    @JsonProperty
    private Integer overDueServFee;

    /**
     * 借款时用户年化利率
     */
    @ApiModelProperty(value = "借款时用户年化利率")
    @JsonProperty
    private BigDecimal riskIntRate;
    /**
     * 逾期金额
     */
    @ApiModelProperty(value = "逾期金额")
    @JsonProperty
    private Integer overDueAmt;
    /**
     * 总应还担保费
     */
    @ApiModelProperty(value = "总应还担保费")
    @JsonProperty
    private Integer guaranteeFee;
    /**
     * 总未还担保费
     */
    @ApiModelProperty(value = "总未还担保费")
    @JsonProperty
    private Integer upaidGuarnteeFee;
    /**
     * 到期日期
     */
    @ApiModelProperty(value = "到期日期")
    @JsonProperty
    private Date expireDate;

    /**
     * 退货金额
     */
    @ApiModelProperty(value = "退货金额")
    @JsonProperty
    private Integer returnAmt;
    /**
     * 退货笔数
     */
    @ApiModelProperty(value = "退货笔数")
    @JsonProperty
    private Integer returnCnt;
    /**
     * 订单应退款金额
     */
    @ApiModelProperty(value = "订单应退款金额")
    @JsonProperty
    private Integer schRefundAmt;
    /**
     * 订单实际退款金额
     */
    @ApiModelProperty(value = "订单实际退款金额")
    @JsonProperty
    private Integer totRefundAmt;
    /**
     * 累计补偿退款金额
     */
    @ApiModelProperty(value = "累计补偿退款金额")
    @JsonProperty
    private Integer totCompensateRefund;
    /**
     * 订单是否退款标志
     */
    @ApiModelProperty(value = "订单是否退款标志")
    @JsonProperty
    private Boolean refund;
    /**
     * 优惠券
     */
    @ApiModelProperty(value = "优惠券")
    @JsonProperty
    private String couponId;

    /**
     * 利率单位
     */
    @ApiModelProperty(value = "利率单位 Y|年 M|月 D|日")
    @JsonProperty
    private RatePeriod interestRatePeriod;
    /**
     * 利率
     */
    @ApiModelProperty(value = "利率")
    @JsonProperty
    private BigDecimal interestRate;
    /**
     * 资金方靠档利率
     */
    @ApiModelProperty(value = "资金方靠档利率")
    @JsonProperty
    private BigDecimal fundDepIntRate;
    /**
     * 罚息利率
     */
    @ApiModelProperty(value = "罚息利率")
    @JsonProperty
    private BigDecimal penRate;
    /**
     * 借款时用户年化利率
     */

    /**
     * 资金成本IRR
     */
    @ApiModelProperty(value = "资金成本IRR")
    @JsonProperty
    private BigDecimal fundCostIntRate;
    /**
     * 借据类型
     */
    @ApiModelProperty(value = "借据类型 R|消费分期 C|现金分期 S|账单分期 O|现金分期还账单 T|账单重分期")
    @JsonProperty
    private LoanType loanType;
    /**
     * 订单渠道
     */
    @ApiModelProperty(value = "订单渠道")
    @JsonProperty
    private String channel;
    /**
     * 算费方式
     */
    @ApiModelProperty(value = "算费方式")
    @JsonProperty
    private String calculationMethod;

    /**
     * 外部订单类型
     */
    @ApiModelProperty(value = "外部订单类型")
    @JsonProperty
    private String extOrderType;

    /**
     * 过程标类型
     */
    @ApiModelProperty(value = "过程标类型")
    @JsonProperty
    private String processTagType;
    /**
     * 过程标打标时间
     */
    @ApiModelProperty(value = "过程标打标时间")
    @JsonProperty
    private Date processTagTime;
    /**
     * 过程标出让机构
     */
    @ApiModelProperty(value = "过程标出让机构")
    @JsonProperty
    private String processSoldTo;

    /**
     * 过程标内容
     */
    @ApiModelProperty(value = "过程标内容")
    @JsonProperty
    private String processTagContent;

    /**
     * 处理标类型
     */
    @ApiModelProperty(value = "处理标类型")
    @JsonProperty
    private String handleTagType;
    /**
     * 处理标打标时间
     */
    @ApiModelProperty(value = "处理标打标时间")
    @JsonProperty
    private Date handleTagTime;
    /**
     * 处理标出让机构
     */
    @ApiModelProperty(value = "处理标出让机构")
    @JsonProperty
    private String handleSoldTo;

    /**
     * 处理标内容
     */
    @ApiModelProperty(value = "处理标内容")
    @JsonProperty
    private String handleTagContent;

    /**
     * 全额退货标识
     */
    @ApiModelProperty(value = "全额退货标识")
    @JsonProperty
    private String fullRefundInd;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @JsonProperty
    private Date createdAt;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @JsonProperty
    private Date updatedAt;

    /**
     * 订单描述
     */
    @ApiModelProperty(value = "订单描述")
    @JsonProperty
    private String orderRespDesc;
    /**
     * 期供
     */
    @ApiModelProperty(value = "期供")
    @JsonProperty
    private List<LoanTermNewItemFeignV2> termList;


    /**
     * 借款相关配置
     */
    @ApiModelProperty(value = "借款相关配置")
    @JsonProperty
    private LendConfigs lendConfigs;

    /**
     * 结清相关配置
     */
    @ApiModelProperty(value = "结清相关配置")
    @JsonProperty
    private SettleConfigs settleConfigs;

    /**
     * 罚息相关配置
     */
    @ApiModelProperty(value = "罚息相关配置")
    @JsonProperty
    private PenaltyConfigs penaltyConfigs;

    /**
     * LPR
     */
    @ApiModelProperty(value = "LPR")
    @JsonProperty
    private BigDecimal lpr;

    /**
     * 订单收费上限
     */
    @ApiModelProperty(value = "订单收费上限")
    @JsonProperty
    private BigDecimal upperLimitOfRate;

    /**
     * 名义年化
     */
    @ApiModelProperty(value = "名义年化")
    @JsonProperty
    private BigDecimal interestAprRate;

    /**
     * 算费版本信息
     */
    @ApiModelProperty(value = "算费版本信息")
    @JsonProperty
    private CalculatorVersionEnum calculatorVersion;

    /**
     * 核心订单状态
     *
     * @see StageOrderStatus
     */
    @ApiModelProperty(value = "核心订单状态")
    @JsonProperty
    private String lendStatus;

    /**
     * 请款时间
     */
    @ApiModelProperty(value = "请款时间")
    @JsonProperty
    private Date applyTime;

    /**
     * 总可退金额
     * 总可退金额 = 已还利息+已还担保费+已还提前结清手续费+已还违约金+已还罚息-客户还款已退金额（补偿退款金额）-还款返现已退金额-优惠返现已退金额
     */
    @ApiModelProperty(value = "总可退金额")
    @JsonProperty
    private Integer totalRefundableAmt;

    /**
     * 还款返现可退金额
     * 还款返现可退金额 = Min(还款返现应退金额 - 还款返现已退金额,总可退金额)
     */
    @ApiModelProperty(value = "还款返现可退金额")
    @JsonProperty
    private Integer repayRefundableAmt;

    /**
     * 优惠返现可退金额
     * 优惠返现可退金额 = Min(优惠返现应退金额 - 优惠返现已退金额,总可退金额)
     */
    @ApiModelProperty(value = "优惠返现可退金额")
    @JsonProperty
    private Integer rebateRefundableAmt;

    /**
     * 上次结息时间
     */
    @ApiModelProperty(value = "上次结息时间")
    @JsonProperty
    private Date lastSettleDate;

    /**
     * 上次结息后还利息
     */
    @ApiModelProperty(value = "上次结息后还利息")
    @JsonProperty
    private Integer lastSettlePaidInt;

    /**
     * 上次结息后还担保费
     */
    @ApiModelProperty(value = "上次结息后还担保费")
    @JsonProperty
    private Integer lastSettlePaidGuarFee;

    /**
     * 已还金额
     */
    @ApiModelProperty(value = "已还金额")
    @JsonProperty
    private Integer paidAmt;

    /**
     * 子成分类型列表
     * @see BucketConstants
     */
    @ApiModelProperty(value = "子成分类型列表")
    @JsonProperty
    private List<String> subComponentType;

    @ApiModelProperty(value = "来源")
    @JsonProperty
    private Boolean isHbaseSource;

    /**
     * 担保机构全称
     */
    @ApiModelProperty(value = "担保机构全称")
    @JsonProperty
    private String guaranteeCompany;

    /**
     * 担保机构统一社会信用代码
     */
    @ApiModelProperty(value = "担保机构统一社会信用代码")
    @JsonProperty
    private String guaranteeCreditCode;

    /**
     * 协商还款状态
     * @see cn.sunline.cls.param.enums.NegotiateStatus
     */
    @ApiModelProperty(value = "协商还款状态")
    @JsonProperty
    private String negotiateStatus;

    /**
     * 协商还款时间
     */
    @ApiModelProperty(value = "协商还款时间")
    @JsonProperty
    private Date negotiateDate;

    /**
     * 协商还款失效时间
     */
    @ApiModelProperty(value = "协商还款失效时间")
    @JsonProperty
    private Date negotiateInvalidDate;

    /**
     * 协商还款分期计划
     */
    @ApiModelProperty(value = "协商还款分期计划")
    @JsonProperty
    private List<LoanTermNegotiateItemFeign> negotiateStagePlanList;
    /**
     * 订单是否在贷标识
     * Y:是
     * N:否
     */
    @ApiModelProperty(value = "订单是否在贷标识")
    @JsonProperty
    private String isLending;
    /**
     * 资金标签
     * HOLDING：被资方hold账
     */
    @ApiModelProperty(value = "资金标签")
    @JsonProperty
    private String fundTag;

    @ApiModelProperty("合作主体")
    @JsonProperty
    private String collaborativeEntity;

    /**
     * 是否amc放款
     * Y（是），N（否）
     */
    @ApiModelProperty(value = "是否amc放款")
    @JsonProperty
    private String whetherAmc;

    /**
     * amc主体
     */
    @ApiModelProperty(value = "amc主体")
    @JsonProperty
    private String amcCompany;

    /**
     * 资产管理咨询费
     */
    @ApiModelProperty(value = "资产管理咨询费")
    @JsonProperty
    private Integer amcFee;

    /**
     * 逾期资产管理咨询费
     */
    @ApiModelProperty(value = "逾期资产管理咨询费")
    @JsonProperty
    private Integer overDueAmcFee;

    /**
     * 已还资产管理咨询费
     */
    @ApiModelProperty(value = "已还资产管理咨询费")
    @JsonProperty
    private Integer paidAmcFee;

    /**
     * 是否联合贷款
     */
    @ApiModelProperty(value = "是否联合贷款")
    @JsonProperty
    private String isJointLoan;

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public String getCusOrderNo() {
        return cusOrderNo;
    }

    public void setCusOrderNo(String cusOrderNo) {
        this.cusOrderNo = cusOrderNo;
    }

    public String getExBizOrderId() {
        return exBizOrderId;
    }

    public void setExBizOrderId(String exBizOrderId) {
        this.exBizOrderId = exBizOrderId;
    }

    public String getProductGroupCd() {
        return productGroupCd;
    }

    public void setProductGroupCd(String productGroupCd) {
        this.productGroupCd = productGroupCd;
    }

    public String getProductCd() {
        return productCd;
    }

    public void setProductCd(String productCd) {
        this.productCd = productCd;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductSubCd() {
        return productSubCd;
    }

    public void setProductSubCd(String productSubCd) {
        this.productSubCd = productSubCd;
    }

    public String getBank() {
        return bank;
    }

    public void setBank(String bank) {
        this.bank = bank;
    }

    public String getLendFundCode() {
        return lendFundCode;
    }

    public void setLendFundCode(String lendFundCode) {
        this.lendFundCode = lendFundCode;
    }

    public String getAssetId() {
        return assetId;
    }

    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getBankCardId() {
        return bankCardId;
    }

    public void setBankCardId(String bankCardId) {
        this.bankCardId = bankCardId;
    }

    public Integer getLoanTerm() {
        return loanTerm;
    }

    public void setLoanTerm(Integer loanTerm) {
        this.loanTerm = loanTerm;
    }

    public Integer getLoanPrin() {
        return loanPrin;
    }

    public void setLoanPrin(Integer loanPrin) {
        this.loanPrin = loanPrin;
    }

    public Integer getXfrOutPrin() {
        return xfrOutPrin;
    }

    public void setXfrOutPrin(Integer xfrOutPrin) {
        this.xfrOutPrin = xfrOutPrin;
    }

    public RepayMethod getRepayMethod() {
        return repayMethod;
    }

    public void setRepayMethod(RepayMethod repayMethod) {
        this.repayMethod = repayMethod;
    }

    public Integer getWithdrawAmt() {
        return withdrawAmt;
    }

    public void setWithdrawAmt(Integer withdrawAmt) {
        this.withdrawAmt = withdrawAmt;
    }

    public Date getWithdrawDate() {
        return withdrawDate;
    }

    public void setWithdrawDate(Date withdrawDate) {
        this.withdrawDate = withdrawDate;
    }

    public Integer getTermNo() {
        return termNo;
    }

    public void setTermNo(Integer termNo) {
        this.termNo = termNo;
    }

    public String getLoanStatus() {
        return loanStatus;
    }

    public void setLoanStatus(String loanStatus) {
        this.loanStatus = loanStatus;
    }

    public String getExceedStatus() {
        return exceedStatus;
    }

    public void setExceedStatus(String exceedStatus) {
        this.exceedStatus = exceedStatus;
    }

    public Integer getCurrBal() {
        return currBal;
    }

    public void setCurrBal(Integer currBal) {
        this.currBal = currBal;
    }

    public Integer getUnpaidAmt() {
        return unpaidAmt;
    }

    public void setUnpaidAmt(Integer unpaidAmt) {
        this.unpaidAmt = unpaidAmt;
    }

    public Integer getDepositBal() {
        return depositBal;
    }

    public void setDepositBal(Integer depositBal) {
        this.depositBal = depositBal;
    }

    public Integer getSettleReduceAmount() {
        return settleReduceAmount;
    }

    public void setSettleReduceAmount(Integer settleReduceAmount) {
        this.settleReduceAmount = settleReduceAmount;
    }

    public Date getNextCycleDate() {
        return nextCycleDate;
    }

    public void setNextCycleDate(Date nextCycleDate) {
        this.nextCycleDate = nextCycleDate;
    }

    public Date getLastPaidDate() {
        return lastPaidDate;
    }

    public void setLastPaidDate(Date lastPaidDate) {
        this.lastPaidDate = lastPaidDate;
    }

    public Date getPaidOutDate() {
        return paidOutDate;
    }

    public void setPaidOutDate(Date paidOutDate) {
        this.paidOutDate = paidOutDate;
    }

    public String getCutOverDueStage() {
        return cutOverDueStage;
    }

    public void setCutOverDueStage(String cutOverDueStage) {
        this.cutOverDueStage = cutOverDueStage;
    }

    public Date getOverDueDate() {
        return overDueDate;
    }

    public void setOverDueDate(Date overDueDate) {
        this.overDueDate = overDueDate;
    }

    public Integer getOverDueTerm() {
        return overDueTerm;
    }

    public void setOverDueTerm(Integer overDueTerm) {
        this.overDueTerm = overDueTerm;
    }

    public Integer getOverDueDays() {
        return overDueDays;
    }

    public void setOverDueDays(Integer overDueDays) {
        this.overDueDays = overDueDays;
    }

    public Integer getPenStopDays() {
        return penStopDays;
    }

    public void setPenStopDays(Integer penStopDays) {
        this.penStopDays = penStopDays;
    }

    public Integer getOverDuePrin() {
        return overDuePrin;
    }

    public void setOverDuePrin(Integer overDuePrin) {
        this.overDuePrin = overDuePrin;
    }

    public Integer getOverDueInt() {
        return overDueInt;
    }

    public void setOverDueInt(Integer overDueInt) {
        this.overDueInt = overDueInt;
    }

    public Integer getOverDueGuranteeFee() {
        return overDueGuranteeFee;
    }

    public void setOverDueGuranteeFee(Integer overDueGuranteeFee) {
        this.overDueGuranteeFee = overDueGuranteeFee;
    }

    public Integer getOverDuePen() {
        return overDuePen;
    }

    public void setOverDuePen(Integer overDuePen) {
        this.overDuePen = overDuePen;
    }

    public Integer getOverDueMulctFee() {
        return overDueMulctFee;
    }

    public void setOverDueMulctFee(Integer overDueMulctFee) {
        this.overDueMulctFee = overDueMulctFee;
    }

    public Integer getOverDueLateFee() {
        return overDueLateFee;
    }

    public void setOverDueLateFee(Integer overDueLateFee) {
        this.overDueLateFee = overDueLateFee;
    }

    public Integer getOverDueTxnFee() {
        return overDueTxnFee;
    }

    public void setOverDueTxnFee(Integer overDueTxnFee) {
        this.overDueTxnFee = overDueTxnFee;
    }

    public Integer getOverDueServFee() {
        return overDueServFee;
    }

    public void setOverDueServFee(Integer overDueServFee) {
        this.overDueServFee = overDueServFee;
    }

    public BigDecimal getRiskIntRate() {
        return riskIntRate;
    }

    public void setRiskIntRate(BigDecimal riskIntRate) {
        this.riskIntRate = riskIntRate;
    }

    public Integer getOverDueAmt() {
        return overDueAmt;
    }

    public void setOverDueAmt(Integer overDueAmt) {
        this.overDueAmt = overDueAmt;
    }

    public Integer getGuaranteeFee() {
        return guaranteeFee;
    }

    public void setGuaranteeFee(Integer guaranteeFee) {
        this.guaranteeFee = guaranteeFee;
    }

    public Integer getUpaidGuarnteeFee() {
        return upaidGuarnteeFee;
    }

    public void setUpaidGuarnteeFee(Integer upaidGuarnteeFee) {
        this.upaidGuarnteeFee = upaidGuarnteeFee;
    }

    public Date getExpireDate() {
        return expireDate;
    }

    public void setExpireDate(Date expireDate) {
        this.expireDate = expireDate;
    }

    public Integer getReturnAmt() {
        return returnAmt;
    }

    public void setReturnAmt(Integer returnAmt) {
        this.returnAmt = returnAmt;
    }

    public Integer getReturnCnt() {
        return returnCnt;
    }

    public void setReturnCnt(Integer returnCnt) {
        this.returnCnt = returnCnt;
    }

    public Integer getSchRefundAmt() {
        return schRefundAmt;
    }

    public void setSchRefundAmt(Integer schRefundAmt) {
        this.schRefundAmt = schRefundAmt;
    }

    public Integer getTotRefundAmt() {
        return totRefundAmt;
    }

    public void setTotRefundAmt(Integer totRefundAmt) {
        this.totRefundAmt = totRefundAmt;
    }

    public Integer getTotCompensateRefund() {
        return totCompensateRefund;
    }

    public void setTotCompensateRefund(Integer totCompensateRefund) {
        this.totCompensateRefund = totCompensateRefund;
    }

    public Boolean getRefund() {
        return refund;
    }

    public void setRefund(Boolean refund) {
        this.refund = refund;
    }

    public String getCouponId() {
        return couponId;
    }

    public void setCouponId(String couponId) {
        this.couponId = couponId;
    }

    public RatePeriod getInterestRatePeriod() {
        return interestRatePeriod;
    }

    public void setInterestRatePeriod(RatePeriod interestRatePeriod) {
        this.interestRatePeriod = interestRatePeriod;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public BigDecimal getFundDepIntRate() {
        return fundDepIntRate;
    }

    public void setFundDepIntRate(BigDecimal fundDepIntRate) {
        this.fundDepIntRate = fundDepIntRate;
    }

    public BigDecimal getPenRate() {
        return penRate;
    }

    public void setPenRate(BigDecimal penRate) {
        this.penRate = penRate;
    }

    public BigDecimal getFundCostIntRate() {
        return fundCostIntRate;
    }

    public void setFundCostIntRate(BigDecimal fundCostIntRate) {
        this.fundCostIntRate = fundCostIntRate;
    }

    public LoanType getLoanType() {
        return loanType;
    }

    public void setLoanType(LoanType loanType) {
        this.loanType = loanType;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getCalculationMethod() {
        return calculationMethod;
    }

    public void setCalculationMethod(String calculationMethod) {
        this.calculationMethod = calculationMethod;
    }

    public String getExtOrderType() {
        return extOrderType;
    }

    public void setExtOrderType(String extOrderType) {
        this.extOrderType = extOrderType;
    }

    public String getProcessTagType() {
        return processTagType;
    }

    public void setProcessTagType(String processTagType) {
        this.processTagType = processTagType;
    }

    public Date getProcessTagTime() {
        return processTagTime;
    }

    public void setProcessTagTime(Date processTagTime) {
        this.processTagTime = processTagTime;
    }

    public String getProcessSoldTo() {
        return processSoldTo;
    }

    public void setProcessSoldTo(String processSoldTo) {
        this.processSoldTo = processSoldTo;
    }

    public String getProcessTagContent() {
        return processTagContent;
    }

    public void setProcessTagContent(String processTagContent) {
        this.processTagContent = processTagContent;
    }

    public String getHandleTagType() {
        return handleTagType;
    }

    public void setHandleTagType(String handleTagType) {
        this.handleTagType = handleTagType;
    }

    public Date getHandleTagTime() {
        return handleTagTime;
    }

    public void setHandleTagTime(Date handleTagTime) {
        this.handleTagTime = handleTagTime;
    }

    public String getHandleSoldTo() {
        return handleSoldTo;
    }

    public void setHandleSoldTo(String handleSoldTo) {
        this.handleSoldTo = handleSoldTo;
    }

    public String getHandleTagContent() {
        return handleTagContent;
    }

    public void setHandleTagContent(String handleTagContent) {
        this.handleTagContent = handleTagContent;
    }

    public String getFullRefundInd() {
        return fullRefundInd;
    }

    public void setFullRefundInd(String fullRefundInd) {
        this.fullRefundInd = fullRefundInd;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getOrderRespDesc() {
        return orderRespDesc;
    }

    public void setOrderRespDesc(String orderRespDesc) {
        this.orderRespDesc = orderRespDesc;
    }

    public List<LoanTermNewItemFeignV2> getTermList() {
        return termList;
    }

    public void setTermList(List<LoanTermNewItemFeignV2> termList) {
        this.termList = termList;
    }

    public LendConfigs getLendConfigs() {
        return lendConfigs;
    }

    public void setLendConfigs(LendConfigs lendConfigs) {
        this.lendConfigs = lendConfigs;
    }

    public SettleConfigs getSettleConfigs() {
        return settleConfigs;
    }

    public void setSettleConfigs(SettleConfigs settleConfigs) {
        this.settleConfigs = settleConfigs;
    }

    public PenaltyConfigs getPenaltyConfigs() {
        return penaltyConfigs;
    }

    public void setPenaltyConfigs(PenaltyConfigs penaltyConfigs) {
        this.penaltyConfigs = penaltyConfigs;
    }

    public BigDecimal getLpr() {
        return lpr;
    }

    public void setLpr(BigDecimal lpr) {
        this.lpr = lpr;
    }

    public BigDecimal getUpperLimitOfRate() {
        return upperLimitOfRate;
    }

    public void setUpperLimitOfRate(BigDecimal upperLimitOfRate) {
        this.upperLimitOfRate = upperLimitOfRate;
    }

    public BigDecimal getInterestAprRate() {
        return interestAprRate;
    }

    public void setInterestAprRate(BigDecimal interestAprRate) {
        this.interestAprRate = interestAprRate;
    }

    public CalculatorVersionEnum getCalculatorVersion() {
        return calculatorVersion;
    }

    public void setCalculatorVersion(CalculatorVersionEnum calculatorVersion) {
        this.calculatorVersion = calculatorVersion;
    }

    public String getLendStatus() {
        return lendStatus;
    }

    public void setLendStatus(String lendStatus) {
        this.lendStatus = lendStatus;
    }

    public Date getApplyTime() {
        return applyTime;
    }

    public void setApplyTime(Date applyTime) {
        this.applyTime = applyTime;
    }

    public Integer getTotalRefundableAmt() {
        return totalRefundableAmt;
    }

    public void setTotalRefundableAmt(Integer totalRefundableAmt) {
        this.totalRefundableAmt = totalRefundableAmt;
    }

    public Integer getRebateRefundableAmt() {
        return rebateRefundableAmt;
    }

    public void setRebateRefundableAmt(Integer rebateRefundableAmt) {
        this.rebateRefundableAmt = rebateRefundableAmt;
    }

    public Integer getRepayRefundableAmt() {
        return repayRefundableAmt;
    }

    public void setRepayRefundableAmt(Integer repayRefundableAmt) {
        this.repayRefundableAmt = repayRefundableAmt;
    }

    public Date getLastSettleDate() {
        return lastSettleDate;
    }

    public void setLastSettleDate(Date lastSettleDate) {
        this.lastSettleDate = lastSettleDate;
    }

    public Integer getLastSettlePaidInt() {
        return lastSettlePaidInt;
    }

    public void setLastSettlePaidInt(Integer lastSettlePaidInt) {
        this.lastSettlePaidInt = lastSettlePaidInt;
    }

    public Integer getLastSettlePaidGuarFee() {
        return lastSettlePaidGuarFee;
    }

    public void setLastSettlePaidGuarFee(Integer lastSettlePaidGuarFee) {
        this.lastSettlePaidGuarFee = lastSettlePaidGuarFee;
    }

    public Integer getPaidAmt() {
        return paidAmt;
    }

    public void setPaidAmt(Integer paidAmt) {
        this.paidAmt = paidAmt;
    }

    public List<String> getSubComponentType() {
        return subComponentType;
    }

    public void setSubComponentType(List<String> subComponentType) {
        this.subComponentType = subComponentType;
    }

    public Boolean getHbaseSource() {
        return isHbaseSource;
    }

    public void setHbaseSource(Boolean hbaseSource) {
        this.isHbaseSource = hbaseSource;
    }

    public String getGuaranteeCompany() {
        return guaranteeCompany;
    }

    public void setGuaranteeCompany(String guaranteeCompany) {
        this.guaranteeCompany = guaranteeCompany;
    }

    public String getGuaranteeCreditCode() {
        return guaranteeCreditCode;
    }

    public void setGuaranteeCreditCode(String guaranteeCreditCode) {
        this.guaranteeCreditCode = guaranteeCreditCode;
    }

    public String getNegotiateStatus() {
        return negotiateStatus;
    }

    public void setNegotiateStatus(String negotiateStatus) {
        this.negotiateStatus = negotiateStatus;
    }

    public Date getNegotiateDate() {
        return negotiateDate;
    }

    public void setNegotiateDate(Date negotiateDate) {
        this.negotiateDate = negotiateDate;
    }

    public Date getNegotiateInvalidDate() {
        return negotiateInvalidDate;
    }

    public void setNegotiateInvalidDate(Date negotiateInvalidDate) {
        this.negotiateInvalidDate = negotiateInvalidDate;
    }

    public List<LoanTermNegotiateItemFeign> getNegotiateStagePlanList() {
        return negotiateStagePlanList;
    }

    public void setNegotiateStagePlanList(List<LoanTermNegotiateItemFeign> negotiateStagePlanList) {
        this.negotiateStagePlanList = negotiateStagePlanList;
    }

    public String getIsLending() {
        return isLending;
    }

    public void setIsLending(String isLending) {
        this.isLending = isLending;
    }

    public String getFundTag() {
        return fundTag;
    }

    public void setFundTag(String fundTag) {
        this.fundTag = fundTag;
    }

    public String getCollaborativeEntity() {
        return collaborativeEntity;
    }

    public void setCollaborativeEntity(String collaborativeEntity) {
        this.collaborativeEntity = collaborativeEntity;
    }

    public String getWhetherAmc() {
        return whetherAmc;
    }

    public void setWhetherAmc(String whetherAmc) {
        this.whetherAmc = whetherAmc;
    }

    public String getAmcCompany() {
        return amcCompany;
    }

    public void setAmcCompany(String amcCompany) {
        this.amcCompany = amcCompany;
    }

    public Integer getAmcFee() {
        return amcFee;
    }

    public void setAmcFee(Integer amcFee) {
        this.amcFee = amcFee;
    }

    public Integer getOverDueAmcFee() {
        return overDueAmcFee;
    }

    public void setOverDueAmcFee(Integer overDueAmcFee) {
        this.overDueAmcFee = overDueAmcFee;
    }

    public Integer getPaidAmcFee() {
        return paidAmcFee;
    }

    public void setPaidAmcFee(Integer paidAmcFee) {
        this.paidAmcFee = paidAmcFee;
    }

    public String getIsJointLoan() {
        return isJointLoan;
    }

    public void setIsJointLoan(String isJointLoan) {
        this.isJointLoan = isJointLoan;
    }
}
