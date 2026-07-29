package cn.sunline.cls.own.surface.api.loanInq.protocol;

import java.io.Serializable;

/** 
 * <p>贷款申请查询请求对象</p>
 * @version 1.0 2017年6月23日 Zcoup 修改内容:初版
 */ 
public class LoanApplyInqReq implements Serializable {
    private static final long serialVersionUID = -1455629841693023932L;
    
    private String custName;
    
    private String contrNo;
    
    private String certNo;
    
    private String loanRegStatus;
    
    public String getCustName() {
        return custName;
    }
    
    public void setCustName(String custName) {
        this.custName = custName;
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
    
    public String getLoanRegStatus() {
        return loanRegStatus;
    }
    
    public void setLoanRegStatus(String loanRegStatus) {
        this.loanRegStatus = loanRegStatus;
    }
    
}
