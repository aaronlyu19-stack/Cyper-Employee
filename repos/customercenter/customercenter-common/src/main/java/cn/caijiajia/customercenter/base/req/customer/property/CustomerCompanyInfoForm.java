package cn.caijiajia.customercenter.base.req.customer.property;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 客户名下公司信息
 *
 * @author 黄士民
 * @date 2024/5/18 09:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCompanyInfoForm {

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private String uid;
    /**
     * 客户ID
     */
    @ApiModelProperty("客户ID")
    private String customerNo;
    /**
     * 渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段
     */
    @ApiModelProperty("渠道")
    private String channel;
    /**
     * 统一社会信用代码
     */
    @ApiModelProperty("统一社会信用代码")
    private String unifiedSocialCreditCode;
    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;
    /**
     * 法定代表人
     */
    @ApiModelProperty("法定代表人")
    private String legalName;
    /**
     * 证照编号
     */
    @ApiModelProperty("证照编号")
    private String certNumber;
    /**
     * 注册资本
     */
    @ApiModelProperty("注册资本")
    private Long registerCapital;
    /**
     * 企业类型:个体户、法定代表人、股东、实控人
     */
    @ApiModelProperty("企业类型")
    private String natureOfBusiness;
    /**
     * 成立日期
     */
    @ApiModelProperty("成立日期")
    private Date establishDate;
    /**
     * 营业期限到期日
     */
    @ApiModelProperty("营业期限到期日")
    private Date expireDate;
    /**
     * 经营范围
     */
    @ApiModelProperty("经营范围")
    private String businessScope;
    /**
     * 行业分类
     */
    @ApiModelProperty("行业分类")
    private String industry;
    /**
     * 行业分类代码
     */
    @ApiModelProperty("行业分类代码")
    private String industryCode;
    /**
     * 企业地址
     */
    @ApiModelProperty("企业地址")
    private String companyAddress;
    /**
     * 登记机关
     */
    @ApiModelProperty("登记机关")
    private String registerAuth;
    /**
     * 登记日期
     */
    @ApiModelProperty("登记日期")
    private Date registerDate;
    /**
     * 登记状态
     */
    @ApiModelProperty("登记状态")
    private String registerStatus;
    /**
     * 年营业额，单位万元
     */
    @ApiModelProperty("年营业额")
    private Long turnover;
    /**
     * 营业执照影像id
     */
    @ApiModelProperty("营业执照影像id")
    private String businessLicenseImgId;
    /**
     * 供应商ID
     */
    @ApiModelProperty("供应商ID")
    private String supplierName;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;
}
