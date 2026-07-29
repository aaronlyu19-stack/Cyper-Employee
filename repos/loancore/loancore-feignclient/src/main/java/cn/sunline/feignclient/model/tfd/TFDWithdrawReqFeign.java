package cn.sunline.feignclient.model.tfd;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 提款提货请求
 * 
 * @author yuyang
 */
public class TFDWithdrawReqFeign extends ReqInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 合同号
	 */
	@NotBlank(message="合同号不能为空")
	@JsonProperty
	private String contrNo;
	
	/**
	 * 提款提货请求域
	 */
	@NotNull(message="提款提货请求域不能为空")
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
	@Valid
	@JsonProperty
	private CouponFeign coupon;
	
	
	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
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
