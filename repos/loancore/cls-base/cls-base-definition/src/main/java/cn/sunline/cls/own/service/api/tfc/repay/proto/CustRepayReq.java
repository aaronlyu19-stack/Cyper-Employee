package cn.sunline.cls.own.service.api.tfc.repay.proto;

import javax.validation.constraints.NotNull;

import cn.sunline.cls.param.enums.DepositPostMethod;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 主动还款req
 * @author liruilin
 */
public class CustRepayReq extends RepayReq{
	private static final long serialVersionUID = -4350050588620818221L;
	/**
	 * 溢缴款入账方式
	 * 主动还款时必须指定
	 * 系统扣款（催收、内管操作员发起的扣款）固定为 D
	 * 缩期、缩额、提前结清 固定为C
	 */
	@NotNull(message="必须指定溢缴款入账方式为空")
	@JsonProperty
	protected DepositPostMethod depositPostMethod;

	public DepositPostMethod getDepositPostMethod() {
		return depositPostMethod;
	}

	public void setDepositPostMethod(DepositPostMethod depositPostMethod) {
		this.depositPostMethod = depositPostMethod;
	}
}
