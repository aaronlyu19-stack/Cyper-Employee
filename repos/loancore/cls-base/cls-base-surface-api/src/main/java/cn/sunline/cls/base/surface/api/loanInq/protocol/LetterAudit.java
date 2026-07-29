/**
 * Project Name:cls-surface-api <br/>
 * File Name:LetterAuditQueryParam.java <br/>
 * Package Name:cn.sunline.cls.own.surface.api.limit.protocol <br/>
 * Date:2017年2月17日上午9:42:58 <br/>
 * Copyright (c) 2017, Sunline All Rights Reserved.
 * 
 */
package cn.sunline.cls.base.surface.api.loanInq.protocol;

import java.io.Serializable;

/**
 * <p>
 * 用信审核查询参数类
 * </p>
 * 
 * @version 1.0 2017年2月17日 Zcoup 修改内容:初版
 */
public class LetterAudit implements Serializable {

    private static final long serialVersionUID = 943774082908011685L;

    /**
     * 合同编号
     */
    private String contrNo;

    /**
     * 申请人姓名（客户姓名）
     */
    private String custName;

    /**
     * 证件号码，联表
     */
    private String certNo;

    /**
     * 申请时间
     */
    private String setupDate;

    /**
     * 审核人
     */
    private String auditUserName;

    /**
     * 审核状态
     */
    private String auditResult;

    /**
     * 是否为历史查询，审核状态条件判断依据：true为历史查询无审核状态要求；false审核状态为：U（未审核）
     */
    private boolean isHistory;

    public boolean getIsHistory() {
        return isHistory;
    }

    public void setIsHistory(boolean isHistory) {
        this.isHistory = isHistory;
    }

    public String getContrNo() {
        return contrNo;
    }

    public void setContrNo(String contrNo) {
        this.contrNo = contrNo;
    }

    public String getCertNo() {
        return certNo;
    }

    public void setCertNo(String certNo) {
        this.certNo = certNo;
    }

    public String getAuditUserName() {
        return auditUserName;
    }

    public void setAuditUserName(String auditUserName) {
        this.auditUserName = auditUserName;
    }

    public String getAuditResult() {
        return auditResult;
    }

    public void setAuditResult(String auditResult) {
        this.auditResult = auditResult;
    }

    public String getCustName() {
        return custName;
    }

    public void setCustName(String custName) {
        this.custName = custName;
    }

    
    public String getSetupDate() {
        return setupDate;
    }

    
    public void setSetupDate(String setupDate) {
        this.setupDate = setupDate;
    }

}
