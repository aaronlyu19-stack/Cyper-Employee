package cn.sunline.cls.param.def;

import java.io.Serializable;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 渠道协作方(导流合作方)
 * 
 * @author 梁飞亭
 */
public class AgentPartner extends Partner implements Serializable {
	private static final long serialVersionUID = -466537792512949312L;
	
	/**
	 * 渠道协作方编号
	 */
	@PropertyInfo(name = "渠道协作方编号", length = 20)
	public String agentPartnerCd;
	
	/**
	 * 渠道协作方名称
	 */
	@PropertyInfo(name = "渠道协作方名称", length = 40)
	public String agentPartnerName;
	
	/**
	 * 渠道协作方备注
	 */
	@PropertyInfo(name = "渠道协作方备注", length = 100)
	public String agentPartnerDesc;
	
	/**
	 * 对公账户
	 */
	public Account corpAcct;
	
	/**
	 * 理赔账户
	 */
	public Account claimsAcct;
	/**
	 * 亿联内部户
	 */
	public Account yillionInternalAcct;


}
