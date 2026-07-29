package cn.sunline.cls.param.def;

import java.io.Serializable;

import javax.validation.constraints.NotBlank;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/** 
 * <p>保障服务方定义</p>
 * @version 1.0 2017年6月12日 Zcoup
 */

public class GuaranteePartner extends Partner implements Serializable {
	private static final long serialVersionUID = -4964454401931726237L;
	
	/** 
	 * 保障服务方代码
	 */  
	@NotBlank
	@PropertyInfo(name="保障服务方代码", length=20)
	public String guarPartnerCd;
	
	/** 
	 * 保障服务方名称
	 */
	@NotBlank
	@PropertyInfo(name="保障服务方名称", length=40)
	public String guarPartnerName;
	
	/** 
	 * 保障服务方备注
	 */
	@NotBlank
	@PropertyInfo(name="保障服务方备注", length=40)
	public String guarPartnerDesc;
	
	/**
	 * 对公账户
	 */
	public Account corpAccount;
	
	/**
	 * 理赔账户
	 */
	public Account claimsAccount;
	
}
