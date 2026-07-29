package cn.sunline.cls.own.service.api.tfm.proto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * @author Lisy
 * @version 1.0 
 */
public class TFMCycleDayReq extends ReqInfo{

	private static final long serialVersionUID = 1L;
	
	/**
	 * 变更后账单日
	 */
	@NotNull(message="变更后账单日不能为空")
	@Max(value=28,message="无效日期")
	@Min(value=1,message="无效日期")
	@JsonProperty
	private Integer newCycleDay;
	
	/**
	 * 借据号
	 */
	@NotBlank(message="借据号不能为空")
	@JsonProperty
	private String billNo;
	
	/**
	 * 卡号
	 */
	@JsonProperty
	private String cardNo;

	public Integer getNewCycleDay() {
		return newCycleDay;
	}

	public void setNewCycleDay(Integer newCycleDay) {
		this.newCycleDay = newCycleDay;
	}
	
	public String getBillNo() {
		return billNo;
	}

	public String getCardNo() {
		return cardNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}
}
