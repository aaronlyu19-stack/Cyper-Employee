/** 
 * Project Name:cls-param-api <br/>
 * File Name:Account.java <br/>
 * Package Name:cn.sunline.cls.param.def <br/> 
 * Date:2017年6月12日上午11:29:09 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;

/** 
 * <p>账户item定义</p>
 * @version 1.0 2017年6月12日 Zcoup 修改内容:初版
 */

public class AccountItem implements Serializable {

    private static final long serialVersionUID = 2376788254542593750L;
    
    /** 
     * 账户类型
     */
    private String acctType;
    /** 
     * 银行账号
     */
    private String acctNo;
    /** 
     * 户名
     */
    private String acctName;
    /** 
     * 开户行
     */
    private String bankCode;
    /** 
     * 开户行名称
     */
    private String bankName;
    /** 
     * 联行号
     */
    private String unionBankNo;
    /** 
     * （银行）预留手机号
     */  
    private String reservedPhone;
    /**
     * 开户所属省
     */
    private String bankProvince;
    /**
     * 开户所属市
     */
    private String bankCity;
    /**
     * 开户所属区、县
     */
    private String bankDistrict;
    
    public String getAcctType() {
        return acctType;
    }
    
    public void setAcctType(String acctType) {
        this.acctType = acctType;
    }
    
    public String getAcctNo() {
        return acctNo;
    }
    
    public void setAcctNo(String acctNo) {
        this.acctNo = acctNo;
    }
    
    public String getAcctName() {
        return acctName;
    }
    
    public void setAcctName(String acctName) {
        this.acctName = acctName;
    }
    
    public String getBankCode() {
        return bankCode;
    }
    
    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }
    
    public String getBankName() {
        return bankName;
    }
    
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
    
    public String getUnionBankNo() {
        return unionBankNo;
    }
    
    public void setUnionBankNo(String unionBankNo) {
        this.unionBankNo = unionBankNo;
    }
    
    public String getReservedPhone() {
        return reservedPhone;
    }
    
    public void setReservedPhone(String reservedPhone) {
        this.reservedPhone = reservedPhone;
    }
    
    public String getBankProvince() {
        return bankProvince;
    }
    
    public void setBankProvince(String bankProvince) {
        this.bankProvince = bankProvince;
    }
    
    public String getBankCity() {
        return bankCity;
    }
    
    public void setBankCity(String bankCity) {
        this.bankCity = bankCity;
    }
    
    public String getBankDistrict() {
        return bankDistrict;
    }
    
    public void setBankDistrict(String bankDistrict) {
        this.bankDistrict = bankDistrict;
    }

}
