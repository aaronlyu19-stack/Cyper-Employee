package cn.sunline.feignclient.model.tfd;

import java.util.Date;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.feignclient.model.tfc.CouponFeign;
import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 开户放款请求
 * 
 * @author yuyang
 */
public class TFDSetupWithdrawReqFeign extends ReqInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 申请单编号
	 */
	@NotBlank(message="申请单编号[applyNo]不能为空")
	@JsonProperty
	private String applyNo;
	
	/**
	 * 合同编号
	 */
	@JsonProperty
	private String contrNo;
	
	/**
	 * 默认分期期数
	 */
	@JsonProperty
	private Integer defaultTerm;
	
	/**
	 * 申请日期
	 */
	@NotNull(message="申请日期[applyDate]不能为空")
	@JsonProperty
	private Date applyDate;
	
	/**
	 * 产品组代码
	 */
	@NotBlank(message="产品组代码[productGroupCd]不能为空")
	@JsonProperty
	private String productGroupCd;
	
	/**
	 * 渠道
	 */
	@JsonProperty
	private String channel;
	
	/**
	 * 客户信息
	 */
	@Valid
	@NotNull(message="客户信息[custInfo]不能为空")
	@JsonProperty
	private CustInfoFeign custInfo;
	
	/**
	 * 提款提货
	 */
	@Valid
	@JsonProperty
	private WithdrawReqFeign withdrawReq;
	
	/**
	 * 协议利率
	 */
	@Valid
	@JsonProperty
	private AgreementRateReqFeign agreementRateReq;
	
	/**
	 * 优惠券信息信息
	 */
	@JsonProperty
	private CouponFeign coupon;

	public String getApplyNo() {
		return applyNo;
	}

	public void setApplyNo(String applyNo) {
		this.applyNo = applyNo;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public Integer getDefaultTerm() {
		return defaultTerm;
	}

	public void setDefaultTerm(Integer defaultTerm) {
		this.defaultTerm = defaultTerm;
	}

	public Date getApplyDate() {
		return applyDate;
	}

	public void setApplyDate(Date applyDate) {
		this.applyDate = applyDate;
	}

	public String getProductGroupCd() {
		return productGroupCd;
	}

	public void setProductGroupCd(String productGroupCd) {
		this.productGroupCd = productGroupCd;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public CustInfoFeign getCustInfo() {
		return custInfo;
	}

	public void setCustInfo(CustInfoFeign custInfo) {
		this.custInfo = custInfo;
	}

	public WithdrawReqFeign getWithdrawReq() {
		return withdrawReq;
	}

	public void setWithdrawReq(WithdrawReqFeign withdrawReq) {
		this.withdrawReq = withdrawReq;
	}

	public AgreementRateReqFeign getAgreementRateReq() {
		return agreementRateReq;
	}

	public void setAgreementRateReq(AgreementRateReqFeign agreementRateReq) {
		this.agreementRateReq = agreementRateReq;
	}

	public CouponFeign getCoupon() {
		return coupon;
	}

	public void setCoupon(CouponFeign coupon) {
		this.coupon = coupon;
	}

}
