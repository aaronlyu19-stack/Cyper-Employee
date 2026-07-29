package cn.sunline.cls.base.service.api.tfd.proto;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.base.service.api.comm.loan.proto.AgreementRateReq;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.yer.dictionary.api.pp.protocol.Coupon;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 提款提货请求
 * 
 * @author yuyang
 */
@ApiModel(value="提款提货请求对象")
public class TFDWithdrawReq extends LockReqInfo {
	private static final long serialVersionUID = 1L;

	/**
	 * 合同号
	 */
	@NotBlank(message="合同号不能为空")
	@JsonProperty
	@ApiModelProperty(value="合同号")
	private String contrNo;
	
	/**
	 * 提款提货请求域
	 */
	@NotNull(message="提款提货请求域不能为空")
	@Valid
	@JsonProperty
	@ApiModelProperty(value="提款提货请求域")
	private WithdrawReq withdrawReq;
	
	/**
	 * 协议利率
	 */
	@Valid
	@JsonProperty
	@ApiModelProperty(value="协议利率")
	private AgreementRateReq agreementRateReq;
	
	/**
	 * 优惠券信息
	 */
	@Valid
	@JsonProperty
	@ApiModelProperty(value="优惠券信息")
	private Coupon coupon;
	
	
	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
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
