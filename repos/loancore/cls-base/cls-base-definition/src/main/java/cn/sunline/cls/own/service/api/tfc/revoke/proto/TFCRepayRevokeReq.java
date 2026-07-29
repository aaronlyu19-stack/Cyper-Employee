package cn.sunline.cls.own.service.api.tfc.revoke.proto;


import java.math.BigDecimal;
import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.base.facility.trial.IncomeOrderRevokeTrial;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.fasterxml.jackson.annotation.JsonProperty;

@ApiModel(value="还款撤销请求体")
public class TFCRepayRevokeReq extends ReqInfo {

    private static final long serialVersionUID = 1L;
    /**
     * 撤销流水号
     */
    @ApiModelProperty(value="撤销流水号")
	@NotBlank(message="撤销流水号不能为空")
	@JsonProperty
    private String revokeBizOrderId;
    /**
     * 入账流水号
     */
    @ApiModelProperty(value="入账流水号")
	@NotBlank(message="入账流水号不能为空")
	@JsonProperty
    private String extBizOrderId;
	
    /**
     * 撤销金额
     */
    @ApiModelProperty(value="撤销金额")
	@NotNull(message="总扣款金额不能为空")
	@DecimalMin(value="0", inclusive=false, message="总扣款金额必须大于0")
	@JsonProperty
    private BigDecimal amount;

	/**
     * 还款渠道
     */
    @ApiModelProperty(value="还款渠道")
	@JsonProperty
    private String channel;

	@NotNull(message="订单入账明细不能为空")
	@Valid
	@ApiModelProperty(value="订单入账明细")
	private List<IncomeOrderRevokeTrial> incomeOrderRevokeTrial;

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

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public List<IncomeOrderRevokeTrial> getIncomeOrderRevokeTrial() {
		return incomeOrderRevokeTrial;
	}

	public void setIncomeOrderRevokeTrial(
			List<IncomeOrderRevokeTrial> incomeOrderRevokeTrial) {
		this.incomeOrderRevokeTrial = incomeOrderRevokeTrial;
	}


}
