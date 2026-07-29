package cn.sunline.cls.own.surface.api.limit.protocol;

import java.io.Serializable;

/**
 * 合同管理请求参数实体类
 * 
 * @author wufy
 *
 */
public class ContractQueryReq implements Serializable {

    private static final long serialVersionUID = 1L;

    private String custName;// 客户姓名
    
    private String certNo;// 证件号码

    private String contrNo;// 合同号

    private String owningBranch;// 分支机构

    private String custManager;// 销售代表

    private String isValid;// 是否有效

    private String setupDate;// 建立日期

    private String budgetPlan;// 资金计划

    private String coOperationNo;// 合作方编号

    private String custId;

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

    public String getCustId() {
        return custId;
    }

    public void setCustId(String custId) {
        this.custId = custId;
    }

    public String getOwningBranch() {
        return owningBranch;
    }

    public void setOwningBranch(String owningBranch) {
        this.owningBranch = owningBranch;
    }

    public String getCustManager() {
        return custManager;
    }

    public void setCustManager(String custManager) {
        this.custManager = custManager;
    }

    public String getIsValid() {
        return isValid;
    }

    public void setIsValid(String isValid) {
        this.isValid = isValid;
    }

    public String getSetupDate() {
        return setupDate;
    }

    public void setSetupDate(String setupDate) {
        this.setupDate = setupDate;
    }

    public String getBudgetPlan() {
        return budgetPlan;
    }

    public void setBudgetPlan(String budgetPlan) {
        this.budgetPlan = budgetPlan;
    }

    public String getCoOperationNo() {
        return coOperationNo;
    }

    public void setCoOperationNo(String coOperationNo) {
        this.coOperationNo = coOperationNo;
    }

    public String getCustName() {
        return custName;
    }

    public void setCustName(String custName) {
        this.custName = custName;
    }

}
