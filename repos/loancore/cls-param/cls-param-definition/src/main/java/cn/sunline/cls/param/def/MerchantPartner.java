package cn.sunline.cls.param.def;

import java.io.Serializable;

import javax.validation.constraints.NotBlank;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/** 
 * <p>商户定义</p>
 * 
 * @author Zcoup
 */

public class MerchantPartner extends Partner implements Serializable {
	public static final long serialVersionUID = -164406705082274593L;
	
	/** 
	 * 商户代码
	 */
	@NotBlank
	@PropertyInfo(name="商户代码", length=20)
	public String merPartnerCd;
	
	/** 
	 * 商户名称
	 */
	@NotBlank
	@PropertyInfo(name="商户名称", length=40)
	public String merPartnerName;
	
	/** 
	 * 商户备注
	 */
	@NotBlank
	@PropertyInfo(name="商户备注", length=40)
	public String merPartnerDesc;
	
	/** 
	 * 商户类型
	 */
	@NotBlank
	@PropertyInfo(name="商户类型", length=20)
	public String merPartnerType;
	
	/**
	 * 对公账户
	 */
	@PropertyInfo(name = "对公账户", length = 19)
	public Account corpAcct;
	
}
