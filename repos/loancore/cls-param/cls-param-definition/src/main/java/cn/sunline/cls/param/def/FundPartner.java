package cn.sunline.cls.param.def;

import java.io.Serializable;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 资金合作方
 * 
 * @author lft
 *
 */
public class FundPartner extends Partner implements Serializable {
	private static final long serialVersionUID = -466537792512949312L;
	
	/**
	 * 资金方代码
	 */
	@PropertyInfo(name = "资金方代码", length = 20)
	public String fundPartnerCd;

	/**
	 * 资金方名称
	 */
	@PropertyInfo(name = "资金方名称", length = 40)
	public String fundPartnerName;
	
	/**
	 * 资金方备注
	 */
	@PropertyInfo(name = "资金方备注", length = 200)
	public String fundPartnerDesc;
	
	/**
	 * 对公账户
	 */
	@PropertyInfo(name = "对公账户", length = 19)
	public Account corpAcct;
	
}
