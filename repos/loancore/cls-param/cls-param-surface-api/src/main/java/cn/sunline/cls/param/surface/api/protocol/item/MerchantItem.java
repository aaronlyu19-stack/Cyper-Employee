/** 
 * Project Name:cls-param-api <br/>
 * File Name:Merchant.java <br/>
 * Package Name:cn.sunline.cls.param.def <br/> 
 * Date:2017年6月9日下午2:20:49 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved. 
 * 
 */
package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;

/** 
 * <p>商户定义</p>
 * @version 1.0 2017年6月9日 Zcoup 修改内容:初版
 */

public class MerchantItem extends PartnerItem implements Serializable {
    private static final long serialVersionUID = 4595450365529686193L;
    // ***********************基本信息***********************
    /** 
     * 商户代码
     */
    public String merPartnerCd;
    
    /** 
     * 商户名称
     */
    public String merPartnerName;
    
    /** 
     * 商户备注
     */
    public String merPartnerDesc;
    
    /** 
     * 商户类型
     */
    public String merPartnerType;
    
    // ***********************对公账户***********************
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

    public  static  final  String P_MER_PARTNER_CD="merPartnerCd";

    public  static  final  String P_MER_PARTNER_NAME="merPartnerName";
    
    public String getMerPartnerCd() {
        return merPartnerCd;
    }
    
    public void setMerPartnerCd(String merPartnerCd) {
        this.merPartnerCd = merPartnerCd;
    }
    
    public String getMerPartnerName() {
        return merPartnerName;
    }
    
    public void setMerPartnerName(String merPartnerName) {
        this.merPartnerName = merPartnerName;
    }
    
    public String getMerPartnerDesc() {
        return merPartnerDesc;
    }
    
    public void setMerPartnerDesc(String merPartnerDesc) {
        this.merPartnerDesc = merPartnerDesc;
    }
    
    public String getMerPartnerType() {
        return merPartnerType;
    }
    
    public void setMerPartnerType(String merPartnerType) {
        this.merPartnerType = merPartnerType;
    }
    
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

}
