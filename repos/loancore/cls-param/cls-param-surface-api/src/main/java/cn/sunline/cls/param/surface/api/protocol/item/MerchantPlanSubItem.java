package cn.sunline.cls.param.surface.api.protocol.item;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

import java.io.Serializable;

/**
 * 商户计划配置
 * 
 * @author lft
 *
 */
public class MerchantPlanSubItem implements Serializable {
	private static final long serialVersionUID = -8273519916561645747L;

	/**
	 * 商户计划代码
	 */
	@PropertyInfo(name = "商户计划代码", length = 20)
	public String merchantPlanCd;
	/**
	 * 商户编号
	 */
	@PropertyInfo(name = "商户编号", length = 20)
	public String merchantCd;

	/**
	 * 商户名称
	 */
	@PropertyInfo(name = "商户名称", length = 20)
	public String merchantName;

	/**
	 * 佣金比例
	 */
	@PropertyInfo(name = "佣金比例", length = 20)
	public String commissionRate;

	/**
	 * 保证金比例
	 */
	@PropertyInfo(name = "保证金比例", length = 20)
	public String securityDeposit;

	/**
	 * 贴息比例
	 */
	@PropertyInfo(name = "贴息比例", length = 20)
	public String discountRate;

	/**
	 * 结算方式
	 */
	@PropertyInfo(name = "结算方式", length = 20)
	public String balanceMethod;
	/**
	 * 理赔标识
	 */
	@PropertyInfo(name = "理赔标识", length = 20)
	public String settleFlag;
	/**
	 * 合作状态
	 */
	@PropertyInfo(name = "合作状态", length = 50)
	public String cooperatingState;

	public String getMerchantPlanCd() {
		return merchantPlanCd;
	}

	public void setMerchantPlanCd(String merchantPlanCd) {
		this.merchantPlanCd = merchantPlanCd;
	}

	public String getMerchantCd() {
		return merchantCd;
	}

	public void setMerchantCd(String merchantCd) {
		this.merchantCd = merchantCd;
	}

	public String getMerchantName() {
		return merchantName;
	}

	public void setMerchantName(String merchantName) {
		this.merchantName = merchantName;
	}

	public String getCommissionRate() {
		return commissionRate;
	}

	public void setCommissionRate(String commissionRate) {
		this.commissionRate = commissionRate;
	}

	public String getSecurityDeposit() {
		return securityDeposit;
	}

	public void setSecurityDeposit(String securityDeposit) {
		this.securityDeposit = securityDeposit;
	}

	public String getDiscountRate() {
		return discountRate;
	}

	public void setDiscountRate(String discountRate) {
		this.discountRate = discountRate;
	}

	public String getBalanceMethod() {
		return balanceMethod;
	}

	public void setBalanceMethod(String balanceMethod) {
		this.balanceMethod = balanceMethod;
	}

	public String getSettleFlag() {
		return settleFlag;
	}

	public void setSettleFlag(String settleFlag) {
		this.settleFlag = settleFlag;
	}

	public String getCooperatingState() {
		return cooperatingState;
	}

	public void setCooperatingState(String cooperatingState2) {
		this.cooperatingState = cooperatingState2;
	}

}
