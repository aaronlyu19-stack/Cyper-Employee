package cn.sunline.cls.own.service.api.tnt.proto;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.base.service.api.comm.loan.proto.AgreementRateReq;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 借款试算请求
 * 
 * @author yuyang
 */
public class TNTWithdrawReq extends ReqInfo {
	private static final long serialVersionUID = 1L;

	
	/**
	 * 产品代码
	 */
	@NotNull(message="产品代码[productCd]不能为空")
	@JsonProperty
	private String productCd;
	
	/**
	 * 放款信息
	 */
	@JsonProperty
	private WithdrawReq withdrawReq;
	
	/**
	 * 协议利率
	 */
	@Valid
	@JsonProperty
	private AgreementRateReq agreementReq;
	
	/**
	 * 数据维度
	 */
	@JsonProperty
	private String range;

	
	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}

	public WithdrawReq getWithdrawReq() {
		return withdrawReq;
	}

	public void setWithdrawReq(WithdrawReq withdrawReq) {
		this.withdrawReq = withdrawReq;
	}

	public AgreementRateReq getAgreementReq() {
		return agreementReq;
	}

	public void setAgreementReq(AgreementRateReq agreementReq) {
		this.agreementReq = agreementReq;
	}

	public String getRange() {
		return range;
	}

	public void setRange(String range) {
		this.range = range;
	}
	
}
