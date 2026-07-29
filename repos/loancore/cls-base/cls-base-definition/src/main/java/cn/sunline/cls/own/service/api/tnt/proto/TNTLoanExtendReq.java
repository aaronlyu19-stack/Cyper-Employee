package cn.sunline.cls.own.service.api.tnt.proto;

import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * @author Lisy
 * @date 2017年6月3日
 * @version 1.0 
 */
public class TNTLoanExtendReq extends AdvanceTrialReq{

	private static final long serialVersionUID = 1L;

	/**
	 * 展期后期数
	 */
	@NotNull(message="展期后期数不能为空")
	@JsonProperty
	private Integer applyExtendTerm;

	public Integer getApplyExtendTerm() {
		return applyExtendTerm;
	}

	public void setApplyExtendTerm(Integer applyExtendTerm) {
		this.applyExtendTerm = applyExtendTerm;
	}
}
