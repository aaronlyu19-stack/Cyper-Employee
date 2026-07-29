package cn.sunline.cls.own.service.api.tfb.proto;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 退款结果通知
 * @author LHG
 *
 */
@ApiModel("退款结果通知请求对象")
public class TFBRefundNoticeReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 借据号
	 */
	@ApiModelProperty("借据号")
	@NotBlank(message="借据号不能为空")
	@JsonProperty
	private String billNo;
	
	/**
	 * 退款流水号
	 */
	@ApiModelProperty("退款流水号")
	@NotBlank(message="退款流水号不能为空")
	@JsonProperty
	private String refundSerNo;

	/**
	 * 退款流水号
	 */
	@ApiModelProperty("还款流水号")
	@JsonProperty
	private String repaySerNo;

	/**
	 * 应退金额
	 */
	@ApiModelProperty("应退金额")
	@JsonProperty
	private BigDecimal schRefundAmt;
	
	/**
	 * 最终退款成功金额
	 */
	@ApiModelProperty("最终退款成功金额")
	@JsonProperty
	private BigDecimal refundAmt;
	
	/**
	 * 补偿退款金额
	 */
	@ApiModelProperty("补偿退款金额")
	@JsonProperty
	private BigDecimal compensateRefundAmt;
	
	/**
	 * 退款成功渠道
	 */
	@ApiModelProperty("退款成功渠道")
	@JsonProperty
	private String refundChannel;

	/**
	 * 是否推送台账
	 * 默认推送
	 */
	@ApiModelProperty("是否推送台账")
	@JsonProperty
	private Boolean ledgerFlag = true;

	/**
	 *交易时间
	 */
	@ApiModelProperty("交易时间")
	@JsonProperty
	private Date transDate;

	/**
	 * 退款类型
	 */
	@ApiModelProperty("退款类型")
	@JsonProperty
	private String refundType;

	/**
	 * 返现明细
	 */
	@ApiModelProperty("返现明细")
	@JsonProperty
	private List<RebateDetail> rebateDetails = new ArrayList<>();

	/**
	 * 返现分期
	 */
	public static class RebateDetail {

		/**
		 * 分期号
		 */
		private String termId;
		/**
		 * 期数
		 */
		private Integer termNo;
		/**
		 * 返现金额
		 */
		private Integer rebateAmt;

		public String getTermId() {
			return termId;
		}

		public void setTermId(String termId) {
			this.termId = termId;
		}

		public Integer getRebateAmt() {
			return rebateAmt;
		}

		public void setRebateAmt(Integer rebateAmt) {
			this.rebateAmt = rebateAmt;
		}

		public Integer getTermNo() {
			return termNo;
		}

		public void setTermNo(Integer termNo) {
			this.termNo = termNo;
		}
	}


	public BigDecimal getCompensateRefundAmt() {
		return compensateRefundAmt;
	}


	public void setCompensateRefundAmt(BigDecimal compensateRefundAmt) {
		this.compensateRefundAmt = compensateRefundAmt;
	}


	public String getBillNo() {
		return billNo;
	}


	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}


	public String getRefundSerNo() {
		return refundSerNo;
	}


	public void setRefundSerNo(String refundSerNo) {
		this.refundSerNo = refundSerNo;
	}


	public BigDecimal getSchRefundAmt() {
		return schRefundAmt;
	}


	public void setSchRefundAmt(BigDecimal schRefundAmt) {
		this.schRefundAmt = schRefundAmt;
	}


	public BigDecimal getRefundAmt() {
		return refundAmt;
	}


	public void setRefundAmt(BigDecimal refundAmt) {
		this.refundAmt = refundAmt;
	}


	public String getRefundChannel() {
		return refundChannel;
	}


	public void setRefundChannel(String refundChannel) {
		this.refundChannel = refundChannel;
	}

	public Boolean getLedgerFlag() {
		return ledgerFlag;
	}

	public void setLedgerFlag(Boolean ledgerFlag) {
		this.ledgerFlag = ledgerFlag;
	}

	public Date getTransDate() {
		return transDate;
	}

	public void setTransDate(Date transDate) {
		this.transDate = transDate;
	}

	public String getRefundType() {
		return refundType;
	}

	public void setRefundType(String refundType) {
		this.refundType = refundType;
	}

	public List<RebateDetail> getRebateDetails() {
		return rebateDetails;
	}

	public void setRebateDetails(List<RebateDetail> rebateDetails) {
		this.rebateDetails = rebateDetails;
	}

	public String getRepaySerNo() {
		return repaySerNo;
	}

	public void setRepaySerNo(String repaySerNo) {
		this.repaySerNo = repaySerNo;
	}
}
