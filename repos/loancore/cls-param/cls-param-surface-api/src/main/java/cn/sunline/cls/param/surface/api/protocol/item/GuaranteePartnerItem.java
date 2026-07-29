/** 
 * Project Name:cls-param-api <br/>
 * File Name:GuaranteePartner.java <br/>
 * Package Name:cn.sunline.cls.param.def <br/> 
 * Date:2017年6月12日上午11:05:19 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;

import javax.validation.constraints.NotEmpty;


/** 
 * <p>保障服务方定义</p>
 * @version 1.0 2017年6月12日 Zcoup 修改内容:初版
 */

public class GuaranteePartnerItem extends PartnerItem implements Serializable {

    private static final long serialVersionUID = -6702741951879658776L;

    // ***********************基本信息***********************
    /** 
     * 保障服务方代码
     */  
    @NotEmpty
    private String guarPartnerCd;
    /** 
     * 保障服务方名称
     */  
    @NotEmpty
    private String guarPartnerName;
    /** 
     * 保障服务方备注
     */  
    @NotEmpty
    private String guarPartnerDesc;

    // ***********************对公账户***********************
    /** 
     * ----------对公账户对象----------
     * -----用于传递对公账户给页面-----
     */  
    private AccountItem corpAccount;
    
    
    /**
     * --------对公账户详细属性--------
     * ---用于接收页面的对公账户数据---
     */
    
    /** 
     * 账户类型
     */
    private String corpAcctType;
    /** 
     * 银行账号
     */
    private String corpAcctNo;
    /** 
     * 户名
     */
    private String corpAcctName;
    /** 
     * 开户行
     */
    private String corpBankCode;
    /** 
     * 开户行名称
     */
    private String corpBankName;
    /** 
     * 联行号
     */
    private String corpUnionBankNo;
    /** 
     * （银行）预留手机号
     */  
    private String corpReservedPhone;

    // ***********************理赔账户***********************
    /** 
     * ----------理赔账户对象----------
     * -----用于传递理赔账户给页面-----
     */  
    private AccountItem claimsAccount;
    
    /**
     * --------理赔账户详细属性--------
     * ---用于接收页面的理赔账户数据---
     */
    
    /** 
     * 账户类型
     */
    private String claimsAcctType;
    /** 
     * 银行账号
     */
    private String claimsAcctNo;
    /** 
     * 户名
     */
    private String claimsAcctName;
    /** 
     * 开户行
     */
    private String claimsBankCode;
    /** 
     * 开户行名称
     */
    private String claimsBankName;
    /** 
     * 联行号
     */
    private String claimsUnionBankNo;
    /** 
     * （银行）预留手机号
     */  
    private String claimsReservedPhone;
    
    public String getGuarPartnerCd() {
        return guarPartnerCd;
    }
    
    public void setGuarPartnerCd(String guarPartnerCd) {
        this.guarPartnerCd = guarPartnerCd;
    }
    
    public String getGuarPartnerName() {
        return guarPartnerName;
    }
    
    public void setGuarPartnerName(String guarPartnerName) {
        this.guarPartnerName = guarPartnerName;
    }
    
    public String getGuarPartnerDesc() {
        return guarPartnerDesc;
    }
    
    public void setGuarPartnerDesc(String guarPartnerDesc) {
        this.guarPartnerDesc = guarPartnerDesc;
    }
    
    public AccountItem getCorpAccount() {
        return corpAccount;
    }
    
    public void setCorpAccount(AccountItem corpAccount) {
        this.corpAccount = corpAccount;
    }
    
    public AccountItem getClaimsAccount() {
        return claimsAccount;
    }
    
    public void setClaimsAccount(AccountItem claimsAccount) {
        this.claimsAccount = claimsAccount;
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
}
