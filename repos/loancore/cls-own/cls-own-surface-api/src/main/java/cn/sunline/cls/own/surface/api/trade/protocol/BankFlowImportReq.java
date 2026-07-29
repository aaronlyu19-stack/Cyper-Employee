package cn.sunline.cls.own.surface.api.trade.protocol;

import java.io.Serializable;

/** 
 * <p>流水记录查询参数</p>
 * @version 1.0 2017年3月17日 Zcoup 修改内容:初版
 */ 
public class BankFlowImportReq implements Serializable {
    
    private static final long serialVersionUID = 4138851748986032897L;
    
    /** 
     * 文件名
     */  
    private String fileName;
    
    /** 
     * 银行账号
     */  
    private String bankAcctNo;
    
    /** 
     * 交易日期
     */  
    private String txnDate;
    
    /** 
     * 对方账户
     */  
    private String xfrAcctNo;
    
    /** 
     * 文件Id
     */  
    private String fileId;

    
    public String getFileName() {
        return fileName;
    }

    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    
    public String getBankAcctNo() {
        return bankAcctNo;
    }

    
    public void setBankAcctNo(String bankAcctNo) {
        this.bankAcctNo = bankAcctNo;
    }

    
    public String getTxnDate() {
        return txnDate;
    }

    
    public void setTxnDate(String txnDate) {
        this.txnDate = txnDate;
    }

    
    public String getXfrAcctNo() {
        return xfrAcctNo;
    }

    
    public void setXfrAcctNo(String xfrAcctNo) {
        this.xfrAcctNo = xfrAcctNo;
    }

    
    public String getFileId() {
        return fileId;
    }

    
    public void setFileId(String fileId) {
        this.fileId = fileId;
    }
    
    
    
    
}
