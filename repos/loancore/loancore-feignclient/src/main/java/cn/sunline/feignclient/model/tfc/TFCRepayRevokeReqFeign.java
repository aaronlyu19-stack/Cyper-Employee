package cn.sunline.feignclient.model.tfc;


import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;


public class TFCRepayRevokeReqFeign extends ReqInfo {

    private static final long serialVersionUID = 1L;
    /**
     * 撤销流水号
     */
	@NotBlank(message="撤销流水号不能为空")
	@JsonProperty
    private String revokeBizOrderId;
    /**
     * 入账流水号
     */
	@NotBlank(message="入账流水号不能为空")
	@JsonProperty
    private String extBizOrderId;
	
    /**
     * 撤销金额
     */
	@NotNull(message="总扣款金额不能为空")
	@DecimalMin(value="0", inclusive=false, message="总扣款金额必须大于0")
	@JsonProperty
    private Integer amount;

	/**
     * 还款渠道
     */
	@JsonProperty
    private String channel;

	@NotNull(message="订单入账明细不能为空")
	@Valid
	private List<IncomeOrderRevokeTrialFeign> incomeOrderRevokeTrial;

	public String getRevokeBizOrderId() {
		return revokeBizOrderId;
	}

	public void setRevokeBizOrderId(String revokeBizOrderId) {
		this.revokeBizOrderId = revokeBizOrderId;
	}

	public String getExtBizOrderId() {
		return extBizOrderId;
	}

	public void setExtBizOrderId(String extBizOrderId) {
		this.extBizOrderId = extBizOrderId;
	}

	public Integer getAmount() {
		return amount;
	}

	public void setAmount(Integer amount) {
		this.amount = amount;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public List<IncomeOrderRevokeTrialFeign> getIncomeOrderRevokeTrial() {
		return incomeOrderRevokeTrial;
	}

	public void setIncomeOrderRevokeTrial(
			List<IncomeOrderRevokeTrialFeign> incomeOrderRevokeTrial) {
		this.incomeOrderRevokeTrial = incomeOrderRevokeTrial;
	}


}
