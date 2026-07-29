package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;

/**
 * 机构级参数
 * 
 * @author yuyang
 */
public class OrganizationItem implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 机构名称
	 */
	private String organizationName;
	
	/**
	 * 机构描述
	 */
	private String description;
	
	/**
	 * 热线电话
	 */
	private String hotLine;
	
	/**
	 * 机构地址
	 */
	private String address;
	
	/**
	 * 基准币种
	 */
	private String baseCurrency;
	
	/**
	 * 户名
	 */
	private String bankAcctName;
	
	/**
	 * 账号
	 */
	private String bankAcctNo;
	
	/**
	 * 开户行
	 */
	private String bankName;
	
	/**
	 * 联行号
	 */
	private String bankCode;
	
//	/** 
//	 * 入账日期类型
//	 */  
//	private PostDateType postDateType;
	
	/**
	 * 会计并账文件级别
	 * 0|总行级别
	 * 1|一级分行级别
	 */
	private String glLevel;
	
	/**
	 * 是否全量推送催收数据
	 */
	private String isCollectFullDate;

    
    public String getOrganizationName() {
        return organizationName;
    }
    
    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getHotLine() {
        return hotLine;
    }
    
    public void setHotLine(String hotLine) {
        this.hotLine = hotLine;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getBaseCurrency() {
        return baseCurrency;
    }
    
    public void setBaseCurrency(String baseCurrency) {
        this.baseCurrency = baseCurrency;
    }
    
    public String getBankAcctName() {
        return bankAcctName;
    }
    
    public void setBankAcctName(String bankAcctName) {
        this.bankAcctName = bankAcctName;
    }
    
    public String getBankAcctNo() {
        return bankAcctNo;
    }
    
    public void setBankAcctNo(String bankAcctNo) {
        this.bankAcctNo = bankAcctNo;
    }
    
    public String getBankName() {
        return bankName;
    }
    
    public void setBankName(String bankName) {
        this.bankName = bankName;
    }
    
    public String getBankCode() {
        return bankCode;
    }
    
    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }
    
    public String getGlLevel() {
        return glLevel;
    }
    
    public void setGlLevel(String glLevel) {
        this.glLevel = glLevel;
    }
    
    public String getIsCollectFullDate() {
        return isCollectFullDate;
    }
    
    public void setIsCollectFullDate(String isCollectFullDate) {
        this.isCollectFullDate = isCollectFullDate;
    }
}
