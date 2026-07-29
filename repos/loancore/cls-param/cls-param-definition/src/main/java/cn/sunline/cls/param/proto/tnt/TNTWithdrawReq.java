package cn.sunline.cls.param.proto.tnt;

import cn.sunline.rpc.common.txn.process.ReqInfo;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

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
	@NotNull(message = "产品代码[productCd]不能为空")
	private String productCd;

	/**
	 * 放款信息
	 */
	private WithdrawReq withdrawReq;

	/**
	 * 协议利率
	 */
	@Valid
	private AgreementReq agreementReq;

	/**
	 * 数据维度
	 */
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

	public AgreementReq getAgreementReq() {
		return agreementReq;
	}

	public void setAgreementReq(AgreementReq agreementReq) {
		this.agreementReq = agreementReq;
	}

	public String getRange() {
		return range;
	}

	public void setRange(String range) {
		this.range = range;
	}

}
