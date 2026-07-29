package cn.caijiajia.channelcore.service.bo.account;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import cn.caijiajia.channelcore.facade.AbstractSerializable;

public class AccountDetailOutBo extends AbstractSerializable {
	private static final long serialVersionUID = -6024832854906885374L;
    /** 授信额度 **/
    private Integer limit;
    /** 账户可用额度 **/
    private Integer availableLimit;
    /** 账户已使用额度 **/
    private Integer usedLimit;
    /** 交易业务类型 
     * * 账户类型叶子节点 busType（例如：API_ASSET|API_LIGHT|CASH）
     * **/
    private String businessType;
    /** 父节点交易业务类型**/
    private String parentBusinessType;
    /** 当前节点busType（例如：API_ASSET_PPD|API_LIGHT_YQGFUND） **/
    private String lastNodeBusinessType;
    /** 账户过期时间 **/
    private Date accoExpireDate;
    /** 账户创建时间 **/
    private Date accoCreatedDate;
    /** 账户开户渠道 **/
    private String channel;
    /** 账户叶子节点渠道
     * * 轻资产叶子节点是 assetBank（例如：YQGFUND[洋钱罐]）
     * * 重资产叶子节点是channel（例如：PPD）
     *  **/
    private String lastNodeChannel;
    /** 账户状态 （例如：ACTIVE）**/
    private String accountStatus;
    /** 账户逾期状态  M0 M1 M2 **/
    private String accountExceedStatus;
    /** 账户管制码 **/
    private String blockCode;
    /** 用户定价层级 **/
    private String userLevel;
    /** 客户号  **/
    private String customerNo;
    /** 账户号  **/
    private String accountNo;
    /** 费率列表 **/
    private List<FeeRateOutBo> feeRates = new ArrayList<>();
    /** 账户手机号 **/
    private String mobile;
    /** 账户身份证 **/
    private String identificationNo;
    /** 账户姓名 **/
    private String name;
    
	public Integer getLimit() {
		return limit;
	}
	public void setLimit(Integer limit) {
		this.limit = limit;
	}
	public Integer getAvailableLimit() {
		return availableLimit;
	}
	public void setAvailableLimit(Integer availableLimit) {
		this.availableLimit = availableLimit;
	}
	public Integer getUsedLimit() {
		return usedLimit;
	}
	public void setUsedLimit(Integer usedLimit) {
		this.usedLimit = usedLimit;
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
	public String getChannel() {
		return channel;
	}
	public void setChannel(String channel) {
		this.channel = channel;
	}
	public String getAccountStatus() {
		return accountStatus;
	}
	public void setAccountStatus(String accountStatus) {
		this.accountStatus = accountStatus;
	}
	public String getAccountExceedStatus() {
		return accountExceedStatus;
	}
	public void setAccountExceedStatus(String accountExceedStatus) {
		this.accountExceedStatus = accountExceedStatus;
	}
	public String getBlockCode() {
		return blockCode;
	}
	public void setBlockCode(String blockCode) {
		this.blockCode = blockCode;
	}
	public String getUserLevel() {
		return userLevel;
	}
	public void setUserLevel(String userLevel) {
		this.userLevel = userLevel;
	}
	public String getCustomerNo() {
		return customerNo;
	}
	public void setCustomerNo(String customerNo) {
		this.customerNo = customerNo;
	}
	public String getAccountNo() {
		return accountNo;
	}
	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}
	public List<FeeRateOutBo> getFeeRates() {
		return feeRates;
	}
	public void setFeeRates(List<FeeRateOutBo> feeRates) {
		this.feeRates = feeRates;
	}
	public String getLastNodeChannel() {
		return lastNodeChannel;
	}
	public void setLastNodeChannel(String lastNodeChannel) {
		this.lastNodeChannel = lastNodeChannel;
	}
	public String getParentBusinessType() {
		return parentBusinessType;
	}
	public void setParentBusinessType(String parentBusinessType) {
		this.parentBusinessType = parentBusinessType;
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
	public AccountDetailOutBo() {
		super();
	}
}
