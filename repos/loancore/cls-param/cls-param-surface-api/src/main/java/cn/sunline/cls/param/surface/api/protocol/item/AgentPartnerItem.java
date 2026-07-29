package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/***
 * 渠道管理
 * 
 * @author 梁飞亭
 */
public class AgentPartnerItem extends PartnerItem implements Serializable {
	private static final long serialVersionUID = -466537792512949312L;
	
	// ***********************基本信息***********************
	/**
	 * 渠道协作方编号
	 */
	@PropertyInfo(name = "渠道协作方编号", length = 20)
	private String agentPartnerCd;
	/**
	 * 渠道协作方名称
	 */
	@PropertyInfo(name = "渠道协作方名称", length = 40)
	private String agentPartnerName;
	
    /**
     * 渠道协作方备注
     */
	private String agentPartnerDesc;

	// ***********************对公账户***********************
	
	/** 
	 * 对公账户item对象--用于传值到页面
	 */  
	private AccountItem corpAcct;
	
	/**
	 * 账户类型
	 */
	@PropertyInfo(name = "账户类型", length = 20)
	private String corpAcctType;
	/**
	 * 账号
	 */
	@PropertyInfo(name = "账号", length = 19)
	private String corpAcctNo;
	/**
	 * 户名
	 */
	@PropertyInfo(name = "户名", length = 19)
	private String corpAcctName;
	/**
	 * 开户银行
	 */
	@PropertyInfo(name = "开户银行", length = 20)
	private String corpBankCode;
	/**
	 * 开户行名称
	 */
	@PropertyInfo(name = "开户行名称", length = 20)
	private String corpBankName;
	/**
	 * 联行号
	 */
	@PropertyInfo(name = "联行号", length = 20)
	private String corpUnionBankNo;
	/**
	 * 预留手机号
	 */
	@PropertyInfo(name = "预留手机号", length = 20)
	private String corpReservedPhone;

	// ***********************理赔账户***********************
	
	
	/** 
	 * 理赔账户item对象--用于传值到页面
	 */  
	private AccountItem claimsAcct;

	/**
	 * 账户类型
	 */
	@PropertyInfo(name = "账户类型", length = 20)
	private String claimsAcctType;
	/**
	 * 账号
	 */
	@PropertyInfo(name = "账号", length = 19)
	private String claimsAcctNo;
	/**
	 * 户名
	 */
	@PropertyInfo(name = "户名", length = 19)
	private String claimsAcctName;
	/**
	 * 开户银行
	 */
	@PropertyInfo(name = "开户银行", length = 20)
	private String claimsBankCode;
	/**
	 * 开户行名称
	 */
	@PropertyInfo(name = "开户行名称", length = 20)
	private String claimsBankName;
	/**
	 * 联行号
	 */
	@PropertyInfo(name = "联行号", length = 20)
	private String claimsUnionBankNo;
	/**
	 * 预留手机号
	 */
	@PropertyInfo(name = "预留手机号", length = 20)
	private String claimsReservedPhone;

    public String getAgentPartnerCd() {
        return agentPartnerCd;
    }
    
    public void setAgentPartnerCd(String agentPartnerCd) {
        this.agentPartnerCd = agentPartnerCd;
    }
    
    public String getAgentPartnerName() {
        return agentPartnerName;
    }
    
    public void setAgentPartnerName(String agentPartnerName) {
        this.agentPartnerName = agentPartnerName;
    }
    
    public String getAgentPartnerDesc() {
        return agentPartnerDesc;
    }
    
    public void setAgentPartnerDesc(String agentPartnerDesc) {
        this.agentPartnerDesc = agentPartnerDesc;
    }
    
    public String getCorpAcctType() {
        return corpAcctType;
    }
    
    public void setCorpAcctType(String corpAcctType) {
        this.corpAcctType = corpAcctType;
    }
    
    public String getCorpAcctNo() {
        return corpAcctNo;
    }
    
    public void setCorpAcctNo(String corpAcctNo) {
        this.corpAcctNo = corpAcctNo;
    }
    
    public String getCorpAcctName() {
        return corpAcctName;
    }
    
    public void setCorpAcctName(String corpAcctName) {
        this.corpAcctName = corpAcctName;
    }
    
    public String getCorpBankCode() {
        return corpBankCode;
    }
    
    public void setCorpBankCode(String corpBankCode) {
        this.corpBankCode = corpBankCode;
    }
    
    public String getCorpBankName() {
        return corpBankName;
    }
    
    public void setCorpBankName(String corpBankName) {
        this.corpBankName = corpBankName;
    }
    
    public String getCorpUnionBankNo() {
        return corpUnionBankNo;
    }
    
    public void setCorpUnionBankNo(String corpUnionBankNo) {
        this.corpUnionBankNo = corpUnionBankNo;
    }
    
    public String getCorpReservedPhone() {
        return corpReservedPhone;
    }
    
    public void setCorpReservedPhone(String corpReservedPhone) {
        this.corpReservedPhone = corpReservedPhone;
    }
    
    public String getClaimsAcctType() {
        return claimsAcctType;
    }
    
    public void setClaimsAcctType(String claimsAcctType) {
        this.claimsAcctType = claimsAcctType;
    }
    
    public String getClaimsAcctNo() {
        return claimsAcctNo;
    }
    
    public void setClaimsAcctNo(String claimsAcctNo) {
        this.claimsAcctNo = claimsAcctNo;
    }
    
    public String getClaimsAcctName() {
        return claimsAcctName;
    }
    
    public void setClaimsAcctName(String claimsAcctName) {
        this.claimsAcctName = claimsAcctName;
    }
    
    public String getClaimsBankCode() {
        return claimsBankCode;
    }
    
    public void setClaimsBankCode(String claimsBankCode) {
        this.claimsBankCode = claimsBankCode;
    }
    
    public String getClaimsBankName() {
        return claimsBankName;
    }
    
    public void setClaimsBankName(String claimsBankName) {
        this.claimsBankName = claimsBankName;
    }
    
    public String getClaimsUnionBankNo() {
        return claimsUnionBankNo;
    }
    
    public void setClaimsUnionBankNo(String claimsUnionBankNo) {
        this.claimsUnionBankNo = claimsUnionBankNo;
    }
    
    public String getClaimsReservedPhone() {
        return claimsReservedPhone;
    }
    
    public void setClaimsReservedPhone(String claimsReservedPhone) {
        this.claimsReservedPhone = claimsReservedPhone;
    }

    public AccountItem getCorpAcct() {
        return corpAcct;
    }
    
    public void setCorpAcct(AccountItem corpAcct) {
        this.corpAcct = corpAcct;
    }
    
    public AccountItem getClaimsAcct() {
        return claimsAcct;
    }
    
    public void setClaimsAcct(AccountItem claimsAcct) {
        this.claimsAcct = claimsAcct;
    }
}
