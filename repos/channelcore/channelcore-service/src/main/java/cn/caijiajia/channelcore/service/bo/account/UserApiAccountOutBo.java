package cn.caijiajia.channelcore.service.bo.account;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import cn.caijiajia.channelcore.facade.AbstractSerializable;
/**
 * <strong>用户资产渠道账户信息</strong>
 * </br>
 * * ACL 表示最大的授信额度(0610约定资产渠道账户取最大的)
 * </br>
 * @author shaowei.duan
 *
 */
public class UserApiAccountOutBo extends AbstractSerializable {
	private static final long serialVersionUID = -2807326575114808615L;
	/** 还呗用户ID **/
    private String uid;
    /** acl授信额度 **/
    private Integer aclLimit = 0;
    /** acl账户可用额度 **/
    private Integer aclAvailableLimit = 0;
    /** acl交易业务类型 （例如：API_ASSET|API_LIGHT） **/
    private String businessType;
    /** 叶子节点业务类型
     * * 账户类型叶子节点 busType（例如：API_ASSET_PPD|API_ASSET_YQGFUND）
     * **/
    private String lastNodeBusinessType;
    /** 轻资产授信额度 **/
    private Integer lightLimit = 0;
    /** 重资产授信额度 **/
    private Integer assetLimit = 0;
    /** 账户过期时间 **/
    private Date accoExpireDate;
    /** 账户创建时间 **/
    private Date accoCreatedDate;
    /** 资产渠道账户列表 **/
    private List<AccountDetailOutBo> accounts = new ArrayList<>();
    /** 客户号  **/
    private String customerNo;
    /** acl账户对应费率 **/
    private List<FeeRateOutBo> aclFeeRates = new ArrayList<>(); 
    /** 账户状态 **/
    private String accountStatus;
    /** 账户手机号 **/
    private String mobile;
    /** 账户身份证 **/
    private String identificationNo;
    /** 账户姓名 **/
    private String name;
	/** 账户已使用额度 **/
	private Integer usedLimit;
    
	public String getUid() {
		return uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
	public Integer getAclLimit() {
		return aclLimit;
	}
	public void setAclLimit(Integer aclLimit) {
		this.aclLimit = aclLimit;
	}
	public Integer getAclAvailableLimit() {
		return aclAvailableLimit;
	}
	public void setAclAvailableLimit(Integer aclAvailableLimit) {
		this.aclAvailableLimit = aclAvailableLimit;
	}
	public String getBusinessType() {
		return businessType;
	}
	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}
	public Date getAccoExpireDate() {
		return accoExpireDate;
	}
	public void setAccoExpireDate(Date accoExpireDate) {
		this.accoExpireDate = accoExpireDate;
	}
	public Date getAccoCreatedDate() {
		return accoCreatedDate;
	}
	public void setAccoCreatedDate(Date accoCreatedDate) {
		this.accoCreatedDate = accoCreatedDate;
	}
	public List<AccountDetailOutBo> getAccounts() {
		return accounts;
	}
	public void setAccounts(List<AccountDetailOutBo> accounts) {
		this.accounts = accounts;
	}
	public String getCustomerNo() {
		return customerNo;
	}
	public void setCustomerNo(String customerNo) {
		this.customerNo = customerNo;
	}
	public Integer getLightLimit() {
		return lightLimit;
	}
	public void setLightLimit(Integer lightLimit) {
		this.lightLimit = lightLimit;
	}
	public Integer getAssetLimit() {
		return assetLimit;
	}
	public void setAssetLimit(Integer assetLimit) {
		this.assetLimit = assetLimit;
	}
	public List<FeeRateOutBo> getAclFeeRates() {
		return aclFeeRates;
	}
	public void setAclFeeRates(List<FeeRateOutBo> aclFeeRates) {
		this.aclFeeRates = aclFeeRates;
	}
	public String getAccountStatus() {
		return accountStatus;
	}
	public void setAccountStatus(String accountStatus) {
		this.accountStatus = accountStatus;
	}
	public String getLastNodeBusinessType() {
		return lastNodeBusinessType;
	}
	public void setLastNodeBusinessType(String lastNodeBusinessType) {
		this.lastNodeBusinessType = lastNodeBusinessType;
	}
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}
	public String getIdentificationNo() {
		return identificationNo;
	}
	public void setIdentificationNo(String identificationNo) {
		this.identificationNo = identificationNo;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public UserApiAccountOutBo() {
		super();
	}

	public Integer getUsedLimit() {
		return usedLimit;
	}

	public void setUsedLimit(Integer usedLimit) {
		this.usedLimit = usedLimit;
	}
}
