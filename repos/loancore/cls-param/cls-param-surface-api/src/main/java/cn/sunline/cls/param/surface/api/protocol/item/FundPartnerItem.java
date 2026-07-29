package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;

import org.springframework.stereotype.Component;

import cn.sunline.common.annotation.paramdef.PropertyInfo;

/**
 * 资金合作方
 * 
 * @author houhuabing 2017年3月31日 上午10:00:57
 */
@Component
public class FundPartnerItem extends PartnerItem implements Serializable {
	private static final long serialVersionUID = 1L;
	// ***********************基本信息***********************
	/**
	 * 资金方代码
	 */
	@PropertyInfo(name = "资金方代码", length = 20)
	public String fundPartnerCd;

	/**
	 * 资金方名称
	 */
	@PropertyInfo(name = "资金方名称", length = 20)
	public String fundPartnerName;


	// ***********************对公账户***********************
	/**
	 * 账号
	 */
	@PropertyInfo(name = "账号", length = 19)
	public String acctNo;

	/**
	 * 账户类型
	 */
	@PropertyInfo(name = "账户类型", length = 20)
	public String accountType;

	/**
	 * 开户银行
	 */
	@PropertyInfo(name = "开户银行", length = 20)
	public String bankCode;

	/**
	 * 开户所属省
	 */
	@PropertyInfo(name = "开户所属省", length = 20)
	public String bankProvince;
	/**
	 * 开户所属市
	 */
	@PropertyInfo(name = "开户所属市", length = 20)
	public String bankCity;
	/**
	 * 开户所属区、县
	 */
	@PropertyInfo(name = "开户所属区、县", length = 20)
	public String bankDistrict;

	/**
	 * 开户行支行
	 */
	@PropertyInfo(name = "开户行支行", length = 40)
	public String bankName;

	/**
	 * 联行号
	 */
	@PropertyInfo(name = "联行号", length = 20)
	public String unionBankNo;

	public String getFundPartnerCd() {
		return fundPartnerCd;
	}

	public void setFundPartnerCd(String fundPartnerCd) {
		this.fundPartnerCd = fundPartnerCd;
	}

	public String getFundPartnerName() {
		return fundPartnerName;
	}

	public void setFundPartnerName(String fundPartnerName) {
		this.fundPartnerName = fundPartnerName;
	}

	public String getAcctNo() {
		return acctNo;
	}

	public void setAcctNo(String acctNo) {
		this.acctNo = acctNo;
	}

	public String getAccountType() {
		return accountType;
	}

	public void setAccountType(String accountType) {
		this.accountType = accountType;
	}

	public String getBankName() {
		return bankName;
	}

	public void setBankName(String bankName) {
		this.bankName = bankName;
	}

	public String getBankProvince() {
		return bankProvince;
	}

	public void setBankProvince(String bankProvince) {
		this.bankProvince = bankProvince;
	}

	public String getBankCity() {
		return bankCity;
	}

	public void setBankCity(String bankCity) {
		this.bankCity = bankCity;
	}

	public String getBankDistrict() {
		return bankDistrict;
	}

	public void setBankDistrict(String bankDistrict) {
		this.bankDistrict = bankDistrict;
	}
    
    public String getBankCode() {
        return bankCode;
    }
    
    public void setBankCode(String bankCode) {
        this.bankCode = bankCode;
    }
    
    public String getUnionBankNo() {
        return unionBankNo;
    }
    
    public void setUnionBankNo(String unionBankNo) {
        this.unionBankNo = unionBankNo;
    }

}
