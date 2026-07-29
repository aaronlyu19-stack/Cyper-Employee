package cn.sunline.cls.own.service.api.tfc.shrink.proto;

import java.math.BigDecimal;

import cn.sunline.cls.own.service.api.tfc.adv.proto.AdvanceResp;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * @author Lisy
 * @version 1.0
 */
public class TFCShrinkResp extends AdvanceResp {

	private static final long serialVersionUID = 1L;
	/**
	 * 还本金金额
	 */
	@JsonProperty
	private BigDecimal repayPrin;
	/**
	 * 还利息金额
	 */
	@JsonProperty
	private BigDecimal repayInt;
	/**
	 * 还手续费金额
	 */
	@JsonProperty
	private BigDecimal repayTxnFee;
	/**
	 * 灵活还款包减免费用
	 */
	@JsonProperty
	private BigDecimal flexReduceFee;

	public BigDecimal getRepayPrin() {
		return repayPrin;
	}

	public BigDecimal getRepayInt() {
		return repayInt;
	}

	public BigDecimal getRepayTxnFee() {
		return repayTxnFee;
	}

	public BigDecimal getFlexReduceFee() {
		return flexReduceFee;
	}

	public void setRepayPrin(BigDecimal repayPrin) {
		this.repayPrin = repayPrin;
	}

	public void setRepayInt(BigDecimal repayInt) {
		this.repayInt = repayInt;
	}

	public void setRepayTxnFee(BigDecimal repayTxnFee) {
		this.repayTxnFee = repayTxnFee;
	}

	public void setFlexReduceFee(BigDecimal flexReduceFee) {
		this.flexReduceFee = flexReduceFee;
	}
}
