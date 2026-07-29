package cn.sunline.cls.base.facility.attach;

import java.math.BigDecimal;

/**
 * 资金方attach
 */
public class FundsItem {
	/**
	 * 资金计划代码
	 */
	private String fundsPlanCd;
	/**
	 * 资金方代码
	 */
	private String fundsCd;

	/**
	 *  资金方名称
	 */
	private String fundsName;

	/**
	 * 资金方占比
	 * 如 99% -》 0.99
	 */
	private BigDecimal fundsProportion;

	public String getFundsPlanCd() {
		return fundsPlanCd;
	}

	public void setFundsPlanCd(String fundsPlanCd) {
		this.fundsPlanCd = fundsPlanCd;
	}

	public String getFundsCd() {
		return fundsCd;
	}

	public void setFundsCd(String fundsCd) {
		this.fundsCd = fundsCd;
	}

	public String getFundsName() {
		return fundsName;
	}

	public void setFundsName(String fundsName) {
		this.fundsName = fundsName;
	}

	public BigDecimal getFundsProportion() {
		return fundsProportion;
	}

	public void setFundsProportion(BigDecimal fundsProportion) {
		this.fundsProportion = fundsProportion;
	}
}
