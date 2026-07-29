package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户基本信息
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("用户基本信息")
public class UserBaseInfoReq {

    /**
     * 客户姓名
     */
    @ApiModelProperty("用户姓名")
    private String name; //user_apply_info

    /**
     * 身份证-身份证号
     */
    @ApiModelProperty("身份证号")
    private String identificationNo; //user_apply_info

    /**
     * 手机号码
     */
    @ApiModelProperty("注册手机号码")
    private String mobile;

    /**
     * 手机号码
     */
    @ApiModelProperty("审核手机号码")
    private String auditMobile;

    /**
     * 用户学历
     */
    @ApiModelProperty("用户学历  PRIMARY_SCHOOL(\"小学\"),JUNIOR_SCHOOL(\"初中\"),SENIOR_SCHOOL(\"高中\"),\n" +
            "  JUNIOR_COLLEGE(\"大专\"),SECONDARY(\"中专\"),UNDERGRADUATE(\"本科\"),\n" +
            "POSTGRADUATE(\"硕士\"),DOCTOR(\"博士\"),OTHERS(\"其他\")")
    private ApplyEducationEnum educationEnum;  //user_apply_info

    /**
     * 邮箱
     */
    @ApiModelProperty("邮箱 请满足如下正则^([a-z0-9A-Z]+[-|\\\\.]?)+[a-z0-9A-Z]@([a-z0-9A-Z]+(-[a-z0-9A-Z]+)?\\\\.)+[a-zA-Z]{2,}")
    private String email;  //user_apply_info

    /**
     * 婚姻状况
     */
    @ApiModelProperty("婚姻状况: MARRIAGED:已婚 UN_MARRIAGED 未婚 OTHERS-其他")
    private ApplyMarriageEnum marriageEnum; //user_apply_info

    /**
     * 公司名称
     */
    @ApiModelProperty("公司名称")
    private String companyName; //user_apply_info

    @ApiModelProperty("公司所在省")
    private String provinceForCompany;

    @ApiModelProperty("公司所在市")
    private String cityForCompany;

    @ApiModelProperty("公司所在区")
    private String countryTownForCompany;

    @ApiModelProperty("公司电话")
    private String mobileForCompany;

    /**
     * 毕业年限
     */
    @ApiModelProperty("毕业年限")
    private String graduationYears;

    /**
     * 生日
     */
    @ApiModelProperty("生日")
    private String birthDay; //user_apply_info

    @ApiModelProperty("工作类型")
    private String workType;

    @ApiModelProperty("现公司入职时间")
    private String entryDate;

    @ApiModelProperty("公司详细地址")
    private String companyAddress;

    @ApiModelProperty("居住地房产情况 RENT(\"租住\"),SELF_POSSESS(\"自购\")")
    private String residenceType;

    @ApiModelProperty("现居住地年限")
    private String residenceDuration;

    @ApiModelProperty("家庭住址")
    private String residenceAddress;

    @ApiModelProperty("平均月收入")
    private String monthlyIncome;

    @ApiModelProperty("用户问卷信息")
    private String thirdApplyInfo;

    @ApiModelProperty("性别")
    private String sex;



}