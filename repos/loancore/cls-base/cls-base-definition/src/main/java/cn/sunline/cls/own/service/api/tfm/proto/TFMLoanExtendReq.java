package cn.sunline.cls.own.service.api.tfm.proto;

import javax.validation.constraints.NotNull;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.ReqInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * @author Lisy
 * @version 1.0 
 */
public class TFMLoanExtendReq extends ReqInfo{
	private static final long serialVersionUID = 1L;

	/**
	 * 展期后期数
	 */
	@NotNull(message="展期后期数不能为空")
	@JsonProperty
	private Integer applyExtendTerm;
	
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
	/**
	 * 合同号
	 */
	@NotBlank(message="合同号不能为空")
	@JsonProperty
	private String contrNo;

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public Integer getApplyExtendTerm() {
		return applyExtendTerm;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setApplyExtendTerm(Integer applyExtendTerm) {
		this.applyExtendTerm = applyExtendTerm;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}
}
