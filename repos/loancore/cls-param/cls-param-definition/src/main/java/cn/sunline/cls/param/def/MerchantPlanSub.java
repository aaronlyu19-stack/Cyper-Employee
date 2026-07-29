package cn.sunline.cls.param.def;

import java.io.Serializable;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 商户计划配置
 * 
 * @author lft
 *
 */
public class MerchantPlanSub implements Serializable {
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

}
