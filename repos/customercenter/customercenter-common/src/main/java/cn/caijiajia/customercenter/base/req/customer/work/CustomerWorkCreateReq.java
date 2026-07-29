package cn.caijiajia.customercenter.base.req.customer.work;

import cn.caijiajia.customercenter.base.enums.SceneEnum;
import cn.caijiajia.customercenter.base.req.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 客户工作信息创建请求
 *
 * @author 付晓飞
 * @date 2024/5/17 3:01 下午
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
public class CustomerWorkCreateReq extends BaseReq {

    @Builder
    public CustomerWorkCreateReq(String uid, String customerNo, SceneEnum scene, String bizSerial, String channel,
                                 String reason, String workStatus, String workCompanyName, String professionType,
                                 String workAddress, String postCode, String mobile, String position, String duty,
                                 Date workFrom, Date workTo, String unifiedSocialCreditCode,
                                 String businessLicenseImgId, String companyName, String companyAddress,
                                 Date registerDate, String natureOfBusiness, String category,
                                 String companyType, Long turnover) {
        super(uid, customerNo, scene, bizSerial, channel, reason);
        this.workStatus = workStatus;
        this.workCompanyName = workCompanyName;
        this.professionType = professionType;
        this.workAddress = workAddress;
        this.postCode = postCode;
        this.mobile = mobile;
        this.position = position;
        this.duty = duty;
        this.workFrom = workFrom;
        this.workTo = workTo;
        this.unifiedSocialCreditCode = unifiedSocialCreditCode;
        this.businessLicenseImgId = businessLicenseImgId;
        this.companyName = companyName;
        this.companyAddress = companyAddress;
        this.registerDate = registerDate;
        this.natureOfBusiness = natureOfBusiness;
        this.category = category;
        this.companyType = companyType;
        this.turnover = turnover;
    }

    /**
     * 就业状况：11：国家公务员 13：专业技术人员 17：职员 21：企业管理人员 24：工人 27：农民 31：学生 37：现役军人 51：自由职业者 54：个体经营者 70：无业人员 80：退（离）休人员 90：其他 91：在职 99：未知
     */
    @ApiModelProperty("就业状况：11：国家公务员 13：专业技术人员 17：职员 21：企业管理人员 24：工人 27：农民 31：学生 37：现役军人 51：自由职业者 54：个体经营者 70：无业人员 80：退（离）休人员 90：其他 91：在职 99：未知")
    private String workStatus;

    /**
     * 工作单位名称
     */
    @ApiModelProperty("工作单位名称")
    private String workCompanyName;

    /**
     * 单位所属行业
     */
    @ApiModelProperty("单位所属行业")
    private String professionType;

    /**
     * 工作单位所在地
     */
    @ApiModelProperty("工作单位所在地")
    private String workAddress;

    /**
     * 工作单位邮编
     */
    @ApiModelProperty("工作单位邮编")
    private String postCode;

    /**
     * 工作电话
     */
    @ApiModelProperty("工作电话")
    private String mobile;

    /**
     * 职称
     */
    @ApiModelProperty("职称")
    private String position;

    /**
     * 担任职务
     */
    @ApiModelProperty("担任职务")
    private String duty;

    /**
     * 工作开始日期
     */
    @ApiModelProperty("工作开始日期")
    private Date workFrom;

    /**
     * 工作更新日期
     */
    @ApiModelProperty("工作更新日期")
    private Date workTo;

    /**
     * 统一社会信用代码
     */
    @ApiModelProperty("统一社会信用代码")
    private String unifiedSocialCreditCode;

    /**
     * 营业执照影像id
     */
    @ApiModelProperty("营业执照影像id")
    private String businessLicenseImgId;

    /**
     * 企业名称
     */
    @ApiModelProperty("企业名称")
    private String companyName;

    /**
     * 企业地址
     */
    @ApiModelProperty("企业地址")
    private String companyAddress;

    /**
     * 注册日期
     */
    @ApiModelProperty("注册日期")
    private Date registerDate;

    /**
     * 企业性质:个体户、法定代表人、股东、实控人
     */
    @ApiModelProperty("企业性质:个体户、法定代表人、股东、实控人")
    private String natureOfBusiness;

    /**
     * 行业分类
     */
    @ApiModelProperty("行业分类")
    private String category;

    /**
     * 单位性质
     */
    @ApiModelProperty("单位性质")
    private String companyType;

    /**
     * 年营业额，单位万元
     */
    @ApiModelProperty("年营业额，单位万元")
    private Long turnover;
}
