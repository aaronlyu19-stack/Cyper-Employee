package cn.sunline.cls.base.service.api.comm.loan.proto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.LoanType;
import cn.sunline.cls.param.enums.RatePeriod;
import cn.sunline.cls.param.enums.RepayMethod;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 分期明细查询接口
 * @author admin
 *
 */
@ApiModel(value="分期明细查询接口")
public class LoanDetailItem implements Serializable {
	private static final long serialVersionUID = -8225576735173662825L;
	
	/**
	 * 借据编号
	 */
	@ApiModelProperty(value="借据编号")
	@JsonProperty
	private String billNo;
	/**
	 * 客户借款号
	 */
	@ApiModelProperty(value="客户借款号")
	@JsonProperty
	private String cusOrderNo;
	/**
	 * 外部业务订单号
	 */
	@ApiModelProperty(value="外部业务订单号")
	@JsonProperty
	private String exBizOrderId;
	/**
	 * 产品代码
	 */
	@ApiModelProperty(value="产品代码")
	@JsonProperty
	private String productCd;
	/**
	 * 产品名称
	 */
	@ApiModelProperty(value="产品名称")
	@JsonProperty
	private String productName;
	/**
	 * 子产品代码
	 */
	@ApiModelProperty(value="子产品代码")
	@JsonProperty
	private String productSubCd;
	/**
	 * 资方
	 */
	@ApiModelProperty(value="资方")
	@JsonProperty
	private String bank;
	/**
	 * 放款机构
	 */
	@ApiModelProperty(value="放款机构")
	@JsonProperty
	private String lendFundCode;
	/**
	 * 资金包
	 */
	@ApiModelProperty(value="资金包")
	@JsonProperty
	private String assetId;
	/**
	 * 业务类型
	 */
	@ApiModelProperty(value="业务类型")
	@JsonProperty
	private String businessType;
	/**
	 * 借款卡ID
	 */
	@ApiModelProperty(value="借款卡ID")
	@JsonProperty
	private String bankCardId;
	
	/**
	 * 贷款期数
	 */
	@ApiModelProperty(value="贷款期数")
	@JsonProperty
	private Integer loanTerm;
	/**
	 * 贷款本金
	 */
	@ApiModelProperty(value="贷款本金")
	@JsonProperty
	private BigDecimal loanPrin;
	/**
	 * 未到期本金
	 */
	@ApiModelProperty(value="未到期本金")
	@JsonProperty
	private BigDecimal xfrOutPrin;
	/**
	 * 还款方式
	 */
	@ApiModelProperty(value="还款方式 AP|等额本金 AI|等额本息 XF|等本等费 IF|先息后本 OT|一次性还本付息")
	@JsonProperty
	private RepayMethod repayMethod;
	/**
	 * 提款金额
	 */
	@ApiModelProperty(value="提款金额")
	@JsonProperty
	private BigDecimal withdrawAmt;
	/**
	 * 提取日期
	 */
	@ApiModelProperty(value="提取日期")
	@JsonProperty
	private Date withdrawDate;
//	/**
//	 * 放款日期
//	 */
//	@JsonProperty
//	private BigDecimal lendingAmt;
	/**
	 * 当前期数
	 */
	@ApiModelProperty(value="当前期数")
	@JsonProperty
	private Integer termNo;
	/**
	 * 贷款状态
	 */
	@ApiModelProperty(value="贷款状态 N|正常 O|已逾期 C|代偿结清 T|已终止 W|已核销 S|已结清 R|撤单退汇 I|补息退汇 E|资金已出让 A|退货结清")
	@JsonProperty
	private LoanStatus loanStatus;
	/**
	 * 逾期状态(M0-M7)
	 */
	@ApiModelProperty(value="逾期状态(M0-M7)")
	@JsonProperty
	private String exceedStatus;
	/**
	 * 当前余额
	 */
	@ApiModelProperty(value="当前余额")
	@JsonProperty
	private BigDecimal currBal;
	/**
	 * 未还款金额
	 */
	@ApiModelProperty(value="未还款金额")
	@JsonProperty
	private BigDecimal unpaidAmt;
	/**
	 * 溢缴款余额
	 */
	@ApiModelProperty(value="溢缴款余额")
	@JsonProperty
	private BigDecimal depositBal;
	
	/**
	 * 提前结清减免金额
	 */
	@ApiModelProperty(value="提前结清减免金额")
	@JsonProperty
	private BigDecimal settleReduceAmount;
	/**
	 * 下个结息日期
	 */
	@ApiModelProperty(value="下个结息日期")
	@JsonProperty
	private Date nextCycleDate;
	/**
	 * 上次扣款时间
	 */
	@ApiModelProperty(value="上次扣款时间")
	@JsonProperty
	private Date lastPaidDate;
	/**
	 * 订单结清时间
	 */
	@ApiModelProperty(value="订单结清时间")
	@JsonProperty
	private Date paidOutDate;
	
	/**
	 * 日终逾期阶段
	 */
	@ApiModelProperty(value="日终逾期阶段")
	@JsonProperty
	private String cutOverDueStage;
	
	/**
	 * 逾期日期
	 */
	@ApiModelProperty(value="逾期日期")
	@JsonProperty
	private Date overDueDate;
	/**
	 * 逾期期数
	 */
	@ApiModelProperty(value="逾期期数")
	@JsonProperty
	private Integer overDueTerm;
	/**
	 * 逾期天数
	 */
	@ApiModelProperty(value="逾期天数")
	@JsonProperty
	private Integer overDueDays;
	/**
	 * 逾期本金
	 */
	@ApiModelProperty(value="逾期本金")
	@JsonProperty
	private BigDecimal overDuePrin;
	/**
	 * 逾期利息
	 */
	@ApiModelProperty(value="逾期利息")
	@JsonProperty
	private BigDecimal overDueInt;
	/**
	 * 逾期担保费
	 */
	@ApiModelProperty(value="逾期担保费")
	@JsonProperty
	private BigDecimal overDueGuranteeFee;
	/**
	 * 逾期罚息
	 */
	@ApiModelProperty(value="逾期罚息")
	@JsonProperty
	private BigDecimal overDuePen;
	/**
	 * 逾期罚金
	 */
	@ApiModelProperty(value="逾期罚金")
	@JsonProperty
	private BigDecimal overDueMulctFee;
	/**
	 * 逾期滞纳金
	 */
	@ApiModelProperty(value="逾期滞纳金")
	@JsonProperty
	private BigDecimal overDueLateFee;
	/**
	 * 逾期手续费
	 */
	@ApiModelProperty(value="逾期手续费")
	@JsonProperty
	private BigDecimal overDueTxnFee;
	/**
	 * 逾期服务费
	 */
	@ApiModelProperty(value="逾期服务费")
	@JsonProperty
	private BigDecimal overDueServFee;

	/**
	 *  借款时用户年化利率
	 */
	@ApiModelProperty(value="借款时用户年化利率")
	@JsonProperty
	private BigDecimal riskIntRate;
	/**
	 * 逾期金额
	 */
	@ApiModelProperty(value="逾期金额")
	@JsonProperty
	private BigDecimal overDueAmt;
	/**
	 * 总应还担保费
	 */
	@ApiModelProperty(value="总应还担保费")
	@JsonProperty
	private BigDecimal guaranteeFee;
	/**
	 * 总未还担保费
	 */
	@ApiModelProperty(value="总未还担保费")
	@JsonProperty
	private BigDecimal upaidGuarnteeFee;
//	/**
//	 * 已还金额
//	 */
//	@JsonProperty
//	private BigDecimal paidAmt;
	/**
	 * 未还金额
	 */
	// private BigDecimal unpaidAmt;
	
	/**
	 * 到期日期
	 */
	@ApiModelProperty(value="到期日期")
	@JsonProperty
	private Date expireDate;

	/**
	 * 退货金额
	 */
	@ApiModelProperty(value="退货金额")
	@JsonProperty
	private BigDecimal returnAmt;
	/**
	 * 退货笔数
	 */
	@ApiModelProperty(value="退货笔数")
	@JsonProperty
	private Integer returnCnt;
	/**
	 * 订单应退款金额
	 */
	@ApiModelProperty(value="订单应退款金额")
	@JsonProperty
	private BigDecimal schRefundAmt;
	/**
	 * 订单实际退款金额
	 */
	@ApiModelProperty(value="订单实际退款金额")
	@JsonProperty
	private BigDecimal totRefundAmt;
	/**
	 * 累计补偿退款金额
	 */
	@ApiModelProperty(value="累计补偿退款金额")
	@JsonProperty
	private BigDecimal totCompensateRefund;
	/**
	 * 订单是否退款标志
	 */
	@ApiModelProperty(value="订单是否退款标志")
	@JsonProperty
	private Boolean refund;
	/**
	 * 优惠券
	 */
	@ApiModelProperty(value="优惠券")
	@JsonProperty
	private String couponId;

	/**
	 * 利率单位
	 */
	@ApiModelProperty(value="利率单位 Y|年 M|月 D|日")
	@JsonProperty
	private RatePeriod interestRatePeriod;
	/**
	 * 利率
	 */
	@ApiModelProperty(value="利率")
	@JsonProperty
	private BigDecimal interestRate;
	/**
	 * 资金方靠档利率
	 */
	@ApiModelProperty(value="资金方靠档利率")
	@JsonProperty
	private BigDecimal fundDepIntRate;
	/**
	 * 罚息利率
	 */
	@ApiModelProperty(value="罚息利率")
	@JsonProperty
	private BigDecimal penRate;
	/**
	 * 借款时用户年化利率
	 */

	/**
	 * 资金成本IRR
	 */
	@ApiModelProperty(value="资金成本IRR")
	@JsonProperty
	private BigDecimal fundCostIntRate;
	/**
	 * 借据类型
	 */
	@ApiModelProperty(value="借据类型 R|消费分期 C|现金分期 S|账单分期 O|现金分期还账单 T|账单重分期")
	@JsonProperty
	private LoanType loanType;
	/**
	 * 订单渠道
	 */
	@ApiModelProperty(value="订单渠道")
	@JsonProperty
	private String channel;
	/**
	 * 算费方式
	 */
	@ApiModelProperty(value="算费方式")
	@JsonProperty
	private String calculationMethod;
	
	/**
	 * 外部订单类型
	 */
	@ApiModelProperty(value="外部订单类型")
	@JsonProperty
	private String extOrderType;
	
	/**
	 * 过程标类型
	 */
	@ApiModelProperty(value="过程标类型")
	@JsonProperty
	private String processTagType;
	/**
	 * 过程标打标时间
	 */
	@ApiModelProperty(value="过程标打标时间")
	@JsonProperty
	private Date processTagTime;
	/**
	 * 过程标出让机构
	 */
	@ApiModelProperty(value="过程标出让机构")
	@JsonProperty
	private String processSoldTo;
	
	/**
	 * 过程标内容
	 */
	@ApiModelProperty(value="过程标内容")
	@JsonProperty
	private String processTagContent;
	
	/**
	 * 处理标类型
	 */
	@ApiModelProperty(value="处理标类型")
	@JsonProperty
	private String handleTagType;
	/**
	 * 处理标打标时间
	 */
	@ApiModelProperty(value="处理标打标时间")
	@JsonProperty
	private Date handleTagTime;
	/**
	 * 处理标出让机构
	 */
	@ApiModelProperty(value="处理标出让机构")
	@JsonProperty
	private String handleSoldTo;
	
	/**
	 * 处理标内容
	 */
	@ApiModelProperty(value="处理标内容")
	@JsonProperty
	private String handleTagContent;
	
	/**
	 * 全额退货标识
	 */
	@ApiModelProperty(value="全额退货标识")
	@JsonProperty
	private String fullRefundInd;
	
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间")
	@JsonProperty
	private Date createdAt;
	
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value="更新时间")
	@JsonProperty
	private Date updatedAt;
	
	/**
	 * 期供
	 */
	@ApiModelProperty(value="期供")
	@JsonProperty
	private List<TermItem> termList = new ArrayList<TermItem>();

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

	public BigDecimal getLoanPrin() {
		return loanPrin;
	}

	public void setLoanPrin(BigDecimal loanPrin) {
		this.loanPrin = loanPrin;
	}

	public BigDecimal getXfrOutPrin() {
		return xfrOutPrin;
	}

	public void setXfrOutPrin(BigDecimal xfrOutPrin) {
		this.xfrOutPrin = xfrOutPrin;
	}

	public RepayMethod getRepayMethod() {
		return repayMethod;
	}

	public void setRepayMethod(RepayMethod repayMethod) {
		this.repayMethod = repayMethod;
	}

	public BigDecimal getWithdrawAmt() {
		return withdrawAmt;
	}

	public void setWithdrawAmt(BigDecimal withdrawAmt) {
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

	public LoanStatus getLoanStatus() {
		return loanStatus;
	}

	public void setLoanStatus(LoanStatus loanStatus) {
		this.loanStatus = loanStatus;
	}

	public String getExceedStatus() {
		return exceedStatus;
	}

	public void setExceedStatus(String exceedStatus) {
		this.exceedStatus = exceedStatus;
	}

	public BigDecimal getCurrBal() {
		return currBal;
	}

	public void setCurrBal(BigDecimal currBal) {
		this.currBal = currBal;
	}

	public BigDecimal getUnpaidAmt() {
		return unpaidAmt;
	}

	public void setUnpaidAmt(BigDecimal unpaidAmt) {
		this.unpaidAmt = unpaidAmt;
	}

	public BigDecimal getDepositBal() {
		return depositBal;
	}

	public void setDepositBal(BigDecimal depositBal) {
		this.depositBal = depositBal;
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

	public BigDecimal getOverDuePrin() {
		return overDuePrin;
	}

	public void setOverDuePrin(BigDecimal overDuePrin) {
		this.overDuePrin = overDuePrin;
	}

	public BigDecimal getOverDueInt() {
		return overDueInt;
	}

	public void setOverDueInt(BigDecimal overDueInt) {
		this.overDueInt = overDueInt;
	}

	public BigDecimal getOverDueGuranteeFee() {
		return overDueGuranteeFee;
	}

	public void setOverDueGuranteeFee(BigDecimal overDueGuranteeFee) {
		this.overDueGuranteeFee = overDueGuranteeFee;
	}

	public BigDecimal getOverDuePen() {
		return overDuePen;
	}

	public void setOverDuePen(BigDecimal overDuePen) {
		this.overDuePen = overDuePen;
	}

	public BigDecimal getOverDueMulctFee() {
		return overDueMulctFee;
	}

	public void setOverDueMulctFee(BigDecimal overDueMulctFee) {
		this.overDueMulctFee = overDueMulctFee;
	}

	public BigDecimal getOverDueLateFee() {
		return overDueLateFee;
	}

	public void setOverDueLateFee(BigDecimal overDueLateFee) {
		this.overDueLateFee = overDueLateFee;
	}

	public BigDecimal getOverDueTxnFee() {
		return overDueTxnFee;
	}

	public void setOverDueTxnFee(BigDecimal overDueTxnFee) {
		this.overDueTxnFee = overDueTxnFee;
	}

	public BigDecimal getOverDueServFee() {
		return overDueServFee;
	}

	public void setOverDueServFee(BigDecimal overDueServFee) {
		this.overDueServFee = overDueServFee;
	}

	public BigDecimal getOverDueAmt() {
		return overDueAmt;
	}

	public void setOverDueAmt(BigDecimal overDueAmt) {
		this.overDueAmt = overDueAmt;
	}

	public BigDecimal getGuaranteeFee() {
		return guaranteeFee;
	}

	public void setGuaranteeFee(BigDecimal guaranteeFee) {
		this.guaranteeFee = guaranteeFee;
	}

	public BigDecimal getUpaidGuarnteeFee() {
		return upaidGuarnteeFee;
	}

	public void setUpaidGuarnteeFee(BigDecimal upaidGuarnteeFee) {
		this.upaidGuarnteeFee = upaidGuarnteeFee;
	}

	public Date getExpireDate() {
		return expireDate;
	}

	public void setExpireDate(Date expireDate) {
		this.expireDate = expireDate;
	}

	public BigDecimal getReturnAmt() {
		return returnAmt;
	}

	public void setReturnAmt(BigDecimal returnAmt) {
		this.returnAmt = returnAmt;
	}

	public Integer getReturnCnt() {
		return returnCnt;
	}

	public void setReturnCnt(Integer returnCnt) {
		this.returnCnt = returnCnt;
	}

	public BigDecimal getSchRefundAmt() {
		return schRefundAmt;
	}

	public void setSchRefundAmt(BigDecimal schRefundAmt) {
		this.schRefundAmt = schRefundAmt;
	}

	public BigDecimal getTotRefundAmt() {
		return totRefundAmt;
	}

	public void setTotRefundAmt(BigDecimal totRefundAmt) {
		this.totRefundAmt = totRefundAmt;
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

	public BigDecimal getPenRate() {
		return penRate;
	}

	public void setPenRate(BigDecimal penRate) {
		this.penRate = penRate;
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
	
	public List<TermItem> getTermList() {
		return termList;
	}

	public void setTermList(List<TermItem> termList) {
		this.termList = termList;
	}

	public BigDecimal getSettleReduceAmount() {
		return settleReduceAmount;
	}

	public void setSettleReduceAmount(BigDecimal settleReduceAmount) {
		this.settleReduceAmount = settleReduceAmount;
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

	public BigDecimal getFundDepIntRate() {
		return fundDepIntRate;
	}

	public void setFundDepIntRate(BigDecimal fundDepIntRate) {
		this.fundDepIntRate = fundDepIntRate;
	}

	public BigDecimal getFundCostIntRate() {
		return fundCostIntRate;
	}

	public void setFundCostIntRate(BigDecimal fundCostIntRate) {
		this.fundCostIntRate = fundCostIntRate;
	}

	public BigDecimal getRiskIntRate() {
		return riskIntRate;
	}

	public void setRiskIntRate(BigDecimal riskIntRate) {
		this.riskIntRate = riskIntRate;
	}

	public String getFullRefundInd() {
		return fullRefundInd;
	}

	public void setFullRefundInd(String fullRefundInd) {
		this.fullRefundInd = fullRefundInd;
	}

	public String getCutOverDueStage() {
		return cutOverDueStage;
	}

	public void setCutOverDueStage(String cutOverDueStage) {
		this.cutOverDueStage = cutOverDueStage;
	}

	public BigDecimal getTotCompensateRefund() {
		return totCompensateRefund;
	}

	public void setTotCompensateRefund(BigDecimal totCompensateRefund) {
		this.totCompensateRefund = totCompensateRefund;
	}
	
}
