package cn.sunline.cls.own.service.api.tfm.proto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 账单日修改请求体
 * @author gaomeiling
 *
 */
@ApiModel("账单日修改请求对象")
public class TFMBillDayChangeReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 合同号
	 */
	@ApiModelProperty(value = "合同号")
	@NotBlank(message="合同号不能为空")
	@JsonProperty
	private String contrNo;
	
	/**
	 * 	变更后账单日
	 */
	@ApiModelProperty(value = "变更后账单日")
	@NotNull(message="变更后账单日不能为空")
	@JsonProperty
	private Integer newCycleDay;

	/**
	 * 	变更后还款日
	 */
	@ApiModelProperty(value = "变更后还款日")
	@NotNull(message="变更后还款日不能为空")
	@JsonProperty
	private Integer newPmtDay;
	
	/**
	 * 	操作人
	 */
	@ApiModelProperty(value = "操作人")
	@JsonProperty
	private String updatedBy;

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public Integer getNewCycleDay() {
		return newCycleDay;
	}

	public void setNewCycleDay(Integer newCycleDay) {
		this.newCycleDay = newCycleDay;
	}

	public Integer getNewPmtDay() {
		return newPmtDay;
	}

	public void setNewPmtDay(Integer newPmtDay) {
		this.newPmtDay = newPmtDay;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}
	
	

	
}
