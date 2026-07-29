package cn.sunline.cls.base.service.api.comm.loan.proto;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.sunline.cls.param.enums.RepayMethod;
import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;


/**
 * 提货提款请求域</p>
 *  被引用服务列表:</br>
 *  { TFDSetupWithdrawReq}</br>
 *  { TFDWithdrawReq}</br>
 *  { TNTWithdrawReq}</br>
 * 
 * @author yuyang
 */
@ApiModel(value="提货提款请求域")
public class WithdrawReq  extends ReqInfo implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 借据号
	 */
	@NotBlank(message="借据号[billNo]不能为空")
	@JsonProperty
	@ApiModelProperty(value="借据号")
	private String billNo;
	
	/**
	 * 对客订单编号
	 */
	@ApiModelProperty(value="对客订单编号")
	@JsonProperty
	private String cusOrderNo;
	
	/**
	 * 资金方
	 */
	@ApiModelProperty(value="资金方")
	@NotBlank(message="资金方[bank]不能为空")
	@JsonProperty
	private String bank;
	
	/**
	 * 资产
	 */
	@ApiModelProperty(value="资产")
	@NotBlank(message="资产[assetId]不能为空")
	@JsonProperty
	private String assetId;
	
	/**
	 * 放款机构
	 */
	@ApiModelProperty(value="放款机构")
	@JsonProperty
	private String lendFundCode;
	
	/**
	 * 贷款产品代码
	 */
	@ApiModelProperty(value="贷款产品代码")
	@NotBlank(message="贷款产品代码[productCd]不能为空")
	@JsonProperty
	private String productCd;
	
	/**
	 * 贷款子产品
	 */
	@ApiModelProperty(value="贷款子产品")
	@NotBlank(message="贷款子产品[productSubCd]不能为空")
	@JsonProperty
	private String productSubCd;
	
	/**
	 * 外部业务订单号
	 */
	@ApiModelProperty(value="外部业务订单号")
	@NotBlank(message="外部业务订单号[exBizOrderId]不能为空")
	@JsonProperty
	@FlowNodeBizData(type = ContextBizDataType.NO)
	private String exBizOrderId;
	
	/**
	 * 业务类型
	 */
	@ApiModelProperty(value="业务类型")
	@NotBlank(message="业务类型[bussinessType]不能为空")
	@JsonProperty
	private String bussinessType;
	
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
	@NotNull(message="贷款期数[loanTerm]不能为空")
	@JsonProperty
	private Integer loanTerm;
	
	/**
	 * 放款金额
	 */
	@ApiModelProperty(value="放款金额")
	@NotNull(message="放款金额[withdrawAmt]不能为空")
	@DecimalMin(value="0", inclusive=false, message="放款金额[withdrawAmt]必须大于0")
//	@Digits(integer=15, fraction=2)
	@JsonProperty
	private BigDecimal withdrawAmt;
	
	/**
	 * 还款方式
	 */
	@ApiModelProperty(value="还款方式 AP|等额本金 AI|等额本息 XF|等本等费 IF|先息后本 OT|一次性还本付息")
	@PropertyInfo(name="还款方式", length=2)
	@NotNull(message="还款方式[repayMethod]不能为空")
	@JsonProperty
	private RepayMethod repayMethod;
	
	/**
	 * 一次性还本付息时 上送周期数值
	 */
	@ApiModelProperty(value="一次性还本付息时 上送周期数值")
	@JsonProperty
	private Integer cycleInterval;
	
	/**
	 * 外部订单类型
	 */
	@ApiModelProperty(value="外部订单类型")
	@JsonProperty
	private String extOrderType;
	
	/**
	 * 渠道
	 */
	@ApiModelProperty(value="渠道")
	@JsonProperty
	private String channel;

	/**
	 * 是否为联合贷
	 * Y:是
	 * N:否
	 */
	@ApiModelProperty(value = "是否为联合贷")
	@JsonProperty
	private Indicator jointLoan;
	
	/**
	 * 标签
	 */
	@ApiModelProperty(value="标签")
	@JsonProperty
	private String tag;

	public Indicator getJointLoan() {
		return jointLoan;
	}

	public void setJointLoan(Indicator jointLoan) {
		this.jointLoan = jointLoan;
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

	public String getBank() {
		return bank;
	}

	public void setBank(String bank) {
		this.bank = bank;
	}

	public String getAssetId() {
		return assetId;
	}

	public void setAssetId(String assetId) {
		this.assetId = assetId;
	}

	public String getLendFundCode() {
		return lendFundCode;
	}

	public void setLendFundCode(String lendFundCode) {
		this.lendFundCode = lendFundCode;
	}

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}

	public String getProductSubCd() {
		return productSubCd;
	}

	public void setProductSubCd(String productSubCd) {
		this.productSubCd = productSubCd;
	}

	public String getExBizOrderId() {
		return exBizOrderId;
	}

	public void setExBizOrderId(String exBizOrderId) {
		this.exBizOrderId = exBizOrderId;
	}

	public String getBussinessType() {
		return bussinessType;
	}

	public void setBussinessType(String bussinessType) {
		this.bussinessType = bussinessType;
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

	public BigDecimal getWithdrawAmt() {
		return withdrawAmt;
	}

	public void setWithdrawAmt(BigDecimal withdrawAmt) {
		this.withdrawAmt = withdrawAmt;
	}

	public RepayMethod getRepayMethod() {
		return repayMethod;
	}

	public void setRepayMethod(RepayMethod repayMethod) {
		this.repayMethod = repayMethod;
	}

	public Integer getCycleInterval() {
		return cycleInterval;
	}

	public void setCycleInterval(Integer cycleInterval) {
		this.cycleInterval = cycleInterval;
	}

	public String getExtOrderType() {
		return extOrderType;
	}

	public void setExtOrderType(String extOrderType) {
		this.extOrderType = extOrderType;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public String getTag() {
		return tag;
	}

	public void setTag(String tag) {
		this.tag = tag;
	}

}
