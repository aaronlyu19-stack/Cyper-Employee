package cn.sunline.cls.own.service.api.tfc.repay.proto;

import java.math.BigDecimal;
import java.util.Map;

import javax.validation.constraints.NotBlank;

import cn.sunline.cls.own.service.api.tfc.WaiveAble;
import cn.sunline.cls.param.enums.DepositPostMethod;
import cn.sunline.common.enums.Indicator;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 离线还款req
 * @author liruilin
 */
public class OfflineRepayReq extends RepayReq implements WaiveAble{
	private static final long serialVersionUID = -4350050588620818221L;
	
	@JsonProperty
	protected String bankCode;
	@NotBlank(message="离线还款/对公还款需要提供卡姓名")
	@JsonProperty
	protected String custName;
	
	@JsonProperty
	protected Indicator corpRepay;
	/**
	 * 银行流水号(对公还款)
	 */
	@JsonProperty
	private String bankFlowNo;
	
	@JsonProperty
	private String repayRegId;
	
	@JsonProperty
	private Map<String, BigDecimal> waivedMap; 
	
	/**
	 * 溢缴款入账方式
	 * 主动还款时必须指定
	 * 线下还款时
	 * 系统扣款（催收、内管操作员发起的扣款）固定为 D
	 * 缩期、缩额、提前结清 固定为C
	 */
	@JsonProperty
	protected DepositPostMethod depositPostMethod;

	public DepositPostMethod getDepositPostMethod() {
		return depositPostMethod;
	}

	public void setDepositPostMethod(DepositPostMethod depositPostMethod) {
		this.depositPostMethod = depositPostMethod;
	}

	public String getBankCode() {
		return bankCode;
	}
	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}

	public String getCustName() {
		return custName;
	}
	public void setCustName(String custName) {
		this.custName = custName;
	}

	public Indicator getCorpRepay() {
		return corpRepay;
	}

	public void setCorpRepay(Indicator corpRepay) {
		this.corpRepay = corpRepay;
	}

	public String getBankFlowNo() {
		return bankFlowNo;
	}

	public void setBankFlowNo(String bankFlowNo) {
		this.bankFlowNo = bankFlowNo;
	}

	public String getRepayRegId() {
		return repayRegId;
	}

	public void setRepayRegId(String repayRegId) {
		this.repayRegId = repayRegId;
	}

	@Override
	public Map<String, BigDecimal> getWaivedMap() {
		return waivedMap;
	}

	public void setWaivedMap(Map<String, BigDecimal> waivedMap) {
		this.waivedMap = waivedMap;
	}
	
	
}
