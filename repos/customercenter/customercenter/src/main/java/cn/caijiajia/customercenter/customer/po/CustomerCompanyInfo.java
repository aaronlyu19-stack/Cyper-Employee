package cn.caijiajia.customercenter.customer.po;


import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;
import java.util.Objects;

/**
 * 客户名下公司信息表，主要针对小微企业主
 *
 * @author 林选伟
 * @date 2024/4/23 14:16
 */
@Getter
@Setter
@Table(name = "customer_company_info")
public class CustomerCompanyInfo {
    /**
     * 主键自增ID
     */
    @Id
    private Long id;
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 客户ID
     */
    private String customerNo;
    /**
     * 渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段
     */
    private String channel;
    /**
     * 统一社会信用代码
     */
    private String unifiedSocialCreditCode;
    /**
     * 企业名称
     */
    private String companyName;
    /**
     * 法定代表人
     */
    private String legalName;
    /**
     * 证照编号
     */
    private String certNumber;
    /**
     * 注册资本
     */
    private Long registerCapital;
    /**
     * 企业类型:个体户、法定代表人、股东、实控人
     */
    private String natureOfBusiness;
    /**
     * 成立日期
     */
    private Date establishDate;
    /**
     * 营业期限到期日
     */
    private Date expireDate;
    /**
     * 经营范围
     */
    private String businessScope;
    /**
     * 国民经济行业分类代码
     */
    private String industry;
    /**
     * 行业分类代码
     */
    private String industryCode;
    /**
     * 企业地址
     */
    private String companyAddress;
    /**
     * 登记机关
     */
    private String registerAuth;
    /**
     * 登记日期
     */
    private Date registerDate;
    /**
     * 登记状态
     */
    private String registerStatus;
    /**
     * 年营业额，单位万元
     */
    private Long turnover;
    /**
     * 营业执照影像id
     */
    private String businessLicenseImgId;
    /**
     * 供应商ID
     */
    private String supplierName;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        CustomerCompanyInfo that = (CustomerCompanyInfo) object;
        return Objects.equals(uid, that.uid) && Objects.equals(unifiedSocialCreditCode, that.unifiedSocialCreditCode) && Objects.equals(companyName, that.companyName) && Objects.equals(legalName, that.legalName) && Objects.equals(certNumber, that.certNumber) && Objects.equals(registerCapital, that.registerCapital) && Objects.equals(natureOfBusiness, that.natureOfBusiness) && Objects.equals(establishDate, that.establishDate) && Objects.equals(expireDate, that.expireDate) && Objects.equals(businessScope, that.businessScope) && Objects.equals(industry, that.industry) && Objects.equals(industryCode, that.industryCode) && Objects.equals(companyAddress, that.companyAddress) && Objects.equals(registerAuth, that.registerAuth) && Objects.equals(registerDate, that.registerDate) && Objects.equals(registerStatus, that.registerStatus) && Objects.equals(turnover, that.turnover) && Objects.equals(businessLicenseImgId, that.businessLicenseImgId) && Objects.equals(supplierName, that.supplierName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uid, unifiedSocialCreditCode, companyName, legalName, certNumber, registerCapital, natureOfBusiness, establishDate, expireDate, businessScope, industry, industryCode, companyAddress, registerAuth, registerDate, registerStatus, turnover, businessLicenseImgId, supplierName);
    }
}