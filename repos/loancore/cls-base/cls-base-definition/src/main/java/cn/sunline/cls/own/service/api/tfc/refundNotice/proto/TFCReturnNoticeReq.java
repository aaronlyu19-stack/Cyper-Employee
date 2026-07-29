/**
 * 
 */
package cn.sunline.cls.own.service.api.tfc.refundNotice.proto;

import java.math.BigDecimal;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 退货通知接口
 * @author LHG
 *
 */
@ApiModel("退货通知请求对象")
public class TFCReturnNoticeReq extends LockReqInfo {

	private static final long serialVersionUID = 1L;
	
	/**
	 * 合同编号
	 */
	@ApiModelProperty("合同编号")
	@JsonProperty
	private String contrNo;
	
	/**
	 * 借据号
	 */
	@ApiModelProperty("借据号")
	@NotBlank(message="借据号不能为空")
	@JsonProperty
	private String billNo;
	
	/**
	 * 退货流水号
	 */
	@ApiModelProperty("退货流水号")
	@NotBlank(message="退货流水号不能为空")
	@JsonProperty
	private String refundSerNo;
	
	/**
	 * 退货金额
	 */
	@ApiModelProperty("退货金额")
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal returnAmt;
	
	/**
	 * 全部退货标识	
	 */
	@ApiModelProperty("全部退货标识")
	@NotBlank(message="全部退货标识不能为空")
	@JsonProperty
	private String fullRefundInd;
	
	/**
	 * 还款计划列表
	 */
	@ApiModelProperty("还款计划列表")
	@NotNull(message="退货成分列表不能为空")
	@Valid
	@JsonProperty
	private List<RefundList> refundList;

	/**
	 * 退货类型
	 */
	@ApiModelProperty("退货类型")
	@JsonProperty
	private String refundType;

	/**
	 * 营销退货金额
	 */
	@ApiModelProperty("营销退货金额")
	@Digits(integer=19, fraction=0)
	@JsonProperty
	private BigDecimal marketingRefundAmt;

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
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

	public BigDecimal getReturnAmt() {
		return returnAmt;
	}

	public void setReturnAmt(BigDecimal returnAmt) {
		this.returnAmt = returnAmt;
	}

	public String getFullRefundInd() {
		return fullRefundInd;
	}

	public void setFullRefundInd(String fullRefundInd) {
		this.fullRefundInd = fullRefundInd;
	}

	public List<RefundList> getRefundList() {
		return refundList;
	}

	public void setRefundList(List<RefundList> refundList) {
		this.refundList = refundList;
	}

	public String getRefundType() {
		return refundType;
	}

	public void setRefundType(String refundType) {
		this.refundType = refundType;
	}

	public BigDecimal getMarketingRefundAmt() {
		return marketingRefundAmt;
	}

	public void setMarketingRefundAmt(BigDecimal marketingRefundAmt) {
		this.marketingRefundAmt = marketingRefundAmt;
	}
}
