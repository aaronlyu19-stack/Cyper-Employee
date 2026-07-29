package cn.caijiajia.customercenter.base.resp.customer.property;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 客户信息
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerCompanyDto {
    @ApiModelProperty("用户ID")
    private String uid;
    /**
     * 渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段
     */
    @ApiModelProperty("渠道")
    private String channel;

    @ApiModelProperty("法定代表人")
    private String legalName;

    @ApiModelProperty("统一社会信用代码")
    private String unifiedSocialCreditCode;

    @ApiModelProperty("营业执照影像id")
    private String businessLicenseImgId;

    @ApiModelProperty("企业名称")
    private String companyName;

    @ApiModelProperty("企业地址")
    private String companyAddress;

    @ApiModelProperty("注册日期")
    private Date registerDate;

    @ApiModelProperty("企业性质:个体户、法定代表人、股东、实控人")
    private String natureOfBusiness;

    @ApiModelProperty("行业分类")
    private String category;

    @ApiModelProperty("单位性质")
    private String companyType;

    @ApiModelProperty("年营业额，单位万元")
    private Long turnover;

    @ApiModelProperty("营业期限到期日")
    private Date expireDate;

    @ApiModelProperty("国民经济行业分类代码")
    private String industry;

    @ApiModelProperty("行业分类代码")
    private String industryCode;

    @ApiModelProperty("登记状态")
    private String registerStatus;

    @ApiModelProperty("成立日期")
    private Date establishDate;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;
}
