package cn.sunline.cls.base.service.api.tfd.proto;

import java.util.Date;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.base.service.api.comm.cust.proto.CustInfo;
import cn.sunline.cls.base.service.api.comm.loan.proto.AgreementRateReq;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.yer.dictionary.api.pp.protocol.Coupon;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 开户放款请求
 * 
 * @author yuyang
 */
@ApiModel("开户放款请求对象")
public class TFDSetupWithdrawReq extends LockReqInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 申请单编号
	 */
	@ApiModelProperty("申请单编号")
	@NotBlank(message="申请单编号[applyNo]不能为空")
	@JsonProperty
	private String applyNo;
	
	/**
	 * 合同编号
	 */
	@ApiModelProperty("合同编号")
	@JsonProperty
	private String contrNo;
	
	/**
	 * 默认分期期数
	 */
	@ApiModelProperty("默认分期期数")
	@JsonProperty
	private Integer defaultTerm;
	
	/**
	 * 申请日期
	 */
	@ApiModelProperty("申请日期")
	@NotNull(message="申请日期[applyDate]不能为空")
	@JsonProperty
	private Date applyDate;
	
	/**
	 * 产品组代码
	 */
	@ApiModelProperty("产品组代码")
	@NotBlank(message="产品组代码[productGroupCd]不能为空")
	@JsonProperty
	private String productGroupCd;
	
	/**
	 * 渠道
	 */
	@ApiModelProperty("渠道")
	@JsonProperty
	private String channel;
	
	/**
	 * 客户信息
	 */
	@ApiModelProperty("客户信息")
	@Valid
	@NotNull(message="客户信息[custInfo]不能为空")
	@JsonProperty
	private CustInfo custInfo;
	
	/**
	 * 提款提货
	 */
	@ApiModelProperty("提款提货")
	@Valid
	@JsonProperty
	private WithdrawReq withdrawReq;
	
	/**
	 * 协议利率
	 */
	@ApiModelProperty("协议利率")
	@Valid
	@JsonProperty
	private AgreementRateReq agreementRateReq;
	
	/**
	 * 优惠券信息信息
	 */
	@ApiModelProperty("优惠券信息信息")
	@JsonProperty
	private Coupon coupon;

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

	public CustInfo getCustInfo() {
		return custInfo;
	}

	public void setCustInfo(CustInfo custInfo) {
		this.custInfo = custInfo;
	}

	public WithdrawReq getWithdrawReq() {
		return withdrawReq;
	}

	public void setWithdrawReq(WithdrawReq withdrawReq) {
		this.withdrawReq = withdrawReq;
	}

	public AgreementRateReq getAgreementRateReq() {
		return agreementRateReq;
	}

	public void setAgreementRateReq(AgreementRateReq agreementRateReq) {
		this.agreementRateReq = agreementRateReq;
	}

	public Coupon getCoupon() {
		return coupon;
	}

	public void setCoupon(Coupon coupon) {
		this.coupon = coupon;
	}

}
