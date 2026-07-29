package cn.sunline.cls.own.service.api.tfc.repay.proto;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 按账单还款req
 * @author tanghaitao
 */
public class RepayStmtReq extends ReqInfo{
	private static final long serialVersionUID = -1;
	/**
	 * 外部交易流水
	 */
	@NotBlank(message="外部交易流水不能为空")
	@JsonProperty
	protected String exTxnSeq;
	/**
	 * 合同号
	 */
	@NotBlank(message="合同号不能为空")
	@JsonProperty
	protected String contrNo;
    /**
     * 账期
     */
    @NotBlank(message = "账期不能为空")
    @JsonProperty
    private String stmtNo;

	/**
	 * 优惠券
	 */
	@JsonProperty
	protected Coupons coupons;
	public Coupons getCoupons() {
		return coupons;
	}

	public void setCoupons(Coupons coupons) {
		this.coupons = coupons;
	}

	public String getStmtNo() {
		return stmtNo;
	}

	public void setStmtNo(String stmtNo) {
		this.stmtNo = stmtNo;
	}

	public String getExTxnSeq() {
		return exTxnSeq;
	}

	public void setExTxnSeq(String exTxnSeq) {
		this.exTxnSeq = exTxnSeq;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}
	
}
