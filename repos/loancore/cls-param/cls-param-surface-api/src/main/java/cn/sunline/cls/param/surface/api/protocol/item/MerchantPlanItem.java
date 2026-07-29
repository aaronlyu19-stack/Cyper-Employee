package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;

import cn.sunline.common.annotation.paramdef.PropertyInfo;
import cn.sunline.common.enums.Indicator;

/***
 * 商户计划Item
 * 
 * @author 梁飞亭
 *
 */
public class MerchantPlanItem implements Serializable {
	private static final long serialVersionUID = -466537792512949312L;
	/**
	 * 商户计划代码
	 */
	@PropertyInfo(name = "商户计划代码", length = 20)
	public String merchantPlanCd;

	/**
	 * 商户计划名称
	 */
	@PropertyInfo(name = "商户计划名称", length = 40)
	public String merchantPlanName;

	/**
	 * 描述
	 */
	@PropertyInfo(name = "描述", length = 200)
	public String description;

	/**
	 * 是否启用
	 */
	@PropertyInfo(name = "是否启用", length = 50)
	public Indicator status;

	/**
	 * 帮助显示
	 */
	@PropertyInfo(name = "帮助显示", length = 200)
	public String helpViem;

	public String getMerchantPlanCd() {
		return merchantPlanCd;
	}

	public void setMerchantPlanCd(String merchantPlanCd) {
		this.merchantPlanCd = merchantPlanCd;
	}

	public String getMerchantPlanName() {
		return merchantPlanName;
	}

	public void setMerchantPlanName(String merchantPlanName) {
		this.merchantPlanName = merchantPlanName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Indicator getStatus() {
		return status;
	}

	public void setStatus(Indicator status) {
		this.status = status;
	}

	public String getHelpViem() {
		return helpViem;
	}

	public void setHelpViem(String helpViem) {
		this.helpViem = helpViem;
	}

}
