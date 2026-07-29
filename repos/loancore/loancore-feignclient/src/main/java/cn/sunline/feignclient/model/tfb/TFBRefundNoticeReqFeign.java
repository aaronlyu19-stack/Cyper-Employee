package cn.sunline.feignclient.model.tfb;


import javax.validation.constraints.NotBlank;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModelProperty;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 退款结果通知
 * @author LHG
 *
 */
public class TFBRefundNoticeReqFeign extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 借据号
	 */
	@NotBlank(message="借据号不能为空")
	@JsonProperty
	private String billNo;
	
	/**
	 * 退款流水号
	 */
	@NotBlank(message="退款流水号不能为空")
	@JsonProperty
	private String refundSerNo;

	@ApiModelProperty("还款流水号")
	@JsonProperty
	private String repaySerNo;

	/**
	 * 应退金额
	 */
	@JsonProperty
	private Integer schRefundAmt;
	
	/**
	 * 最终退款成功金额
	 */
	@JsonProperty
	private Integer refundAmt;
	
	/**
	 * 补偿退款金额
	 */
	@JsonProperty
	private Integer compensateRefundAmt;
	
	/**
	 * 退款成功渠道
	 */
	@JsonProperty
	private String refundChannel;

	/**
	 *交易时间
	 */
	@JsonProperty
	private Date transDate;

	/**
	 * 退款类型
	 */
	@JsonProperty
	private String refundType;

	/**
	 * 返现明细
	 */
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
	}


	public Integer getCompensateRefundAmt() {
		return compensateRefundAmt;
	}


	public void setCompensateRefundAmt(Integer compensateRefundAmt) {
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


	public Integer getSchRefundAmt() {
		return schRefundAmt;
	}


	public void setSchRefundAmt(Integer schRefundAmt) {
		this.schRefundAmt = schRefundAmt;
	}


	public Integer getRefundAmt() {
		return refundAmt;
	}


	public void setRefundAmt(Integer refundAmt) {
		this.refundAmt = refundAmt;
	}


	public String getRefundChannel() {
		return refundChannel;
	}


	public void setRefundChannel(String refundChannel) {
		this.refundChannel = refundChannel;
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
