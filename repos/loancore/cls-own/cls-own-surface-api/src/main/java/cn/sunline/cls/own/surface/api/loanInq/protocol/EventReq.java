package cn.sunline.cls.own.surface.api.loanInq.protocol;

import java.io.Serializable;

/** 
 * <p>事件查询请求</p>
 * @version 1.0 2017年3月4日 Zcoup 修改内容:初版
 */ 
public class EventReq implements Serializable{

	private static final long serialVersionUID = -5803650109131509954L;
	
	/** 
	 * 客户姓名
	 */  
	private String custName;
	
	/** 
	 * 证件号码
	 */  
	private String certNo;
	
	/** 
	 * 借据号
	 */  
	private String billNo;
	
    /** 
	 * 生效时间
	 */  
	private String setupTime;
	
	/** 
	 * 操作人
	 */  
	private String optUserName;
	
	/** 
	 * 贷款事件类型
	 */  
	private String loanEventType;

	public String getLoanEventType() {
		return loanEventType;
	}

	public void setLoanEventType(String loanEventType) {
		this.loanEventType = loanEventType;
	}
    
    public String getSetupTime() {
        return setupTime;
    }
    
    public void setSetupTime(String setupTime) {
        this.setupTime = setupTime;
    }
    
    public String getOptUserName() {
        return optUserName;
    }
    
    public void setOptUserName(String optUserName) {
        this.optUserName = optUserName;
    }
    
    public String getCustName() {
        return custName;
    }
    
    public void setCustName(String custName) {
        this.custName = custName;
    }
    
    public String getCertNo() {
        return certNo;
    }
    
    public void setCertNo(String certNo) {
        this.certNo = certNo;
    }
    
    public String getBillNo() {
        return billNo;
    }
    
    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }
}
