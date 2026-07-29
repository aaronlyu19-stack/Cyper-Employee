package cn.sunline.feignclient.model.tnq;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.common.enums.Indicator;


/**
 * 合同信息
 * 合同详情查询接口使用 {TNQContractResp}
 * @author chenpengyu 13526652680
 * 2017年3月21日 下午6:04:14
 */
public class ContractInfoFeign implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 合同编号
	 */
	@JsonProperty
	private String contrNo;
	
	/**
	 * 客户编号
	 */
	@JsonProperty
	private String uid;
	
	/**
	 * 产品组代码
	 */
	@JsonProperty
	private String productGroupCd;
	
	
	/**
	 * 锁定码
	 */
	@JsonProperty
	private String blockCode;
	
	
	/**
	 * 建立日期
	 */
	@JsonProperty
	private Date setupDate;
	
	
	/**
	 * 申请日期
	 */
	@JsonProperty
	private Date applyDate;
	
	/**
	 * 签约日期
	 */
	@JsonProperty
	private Date signDate;
	
	
	/**
	 * 是否有效
	 */
	@JsonProperty
	private Indicator isValid;
	
	/**
	 * 客源合作渠道号
	 */
	@JsonProperty
	private String custSource;
	
	/**
	 * 担保单据号
	 */
	@JsonProperty
	private String guarNo;
	
	/**
	 * 渠道
	 */
	@JsonProperty
	private String channel;
	
	
	/**
	 * 借据信息
	 */
	@JsonProperty
	private List<LoanInfoItemFeign> loanList = new ArrayList<LoanInfoItemFeign>();



	public String getContrNo() {
		return contrNo;
	}



	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}



	public String getUid() {
		return uid;
	}



	public void setUid(String uid) {
		this.uid = uid;
	}



	public String getProductGroupCd() {
		return productGroupCd;
	}



	public void setProductGroupCd(String productGroupCd) {
		this.productGroupCd = productGroupCd;
	}



	public String getBlockCode() {
		return blockCode;
	}



	public void setBlockCode(String blockCode) {
		this.blockCode = blockCode;
	}



	public Date getSetupDate() {
		return setupDate;
	}



	public void setSetupDate(Date setupDate) {
		this.setupDate = setupDate;
	}



	public Date getApplyDate() {
		return applyDate;
	}



	public void setApplyDate(Date applyDate) {
		this.applyDate = applyDate;
	}



	public Date getSignDate() {
		return signDate;
	}



	public void setSignDate(Date signDate) {
		this.signDate = signDate;
	}



	public Indicator getIsValid() {
		return isValid;
	}



	public void setIsValid(Indicator isValid) {
		this.isValid = isValid;
	}



	public String getCustSource() {
		return custSource;
	}



	public void setCustSource(String custSource) {
		this.custSource = custSource;
	}



	public String getGuarNo() {
		return guarNo;
	}



	public void setGuarNo(String guarNo) {
		this.guarNo = guarNo;
	}



	public List<LoanInfoItemFeign> getLoanList() {
		return loanList;
	}



	public void setLoanList(List<LoanInfoItemFeign> loanList) {
		this.loanList = loanList;
	}



	public String getChannel() {
		return channel;
	}



	public void setChannel(String channel) {
		this.channel = channel;
	}
	
	
}
