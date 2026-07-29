package cn.caijiajia.channelcore.vo;

import cn.caijiajia.channelcore.constants.enums.ApplyMarriageEnum;
import cn.caijiajia.channelcore.constants.enums.CertificateType;
import cn.caijiajia.channelcore.constants.enums.CreditApplyEducationEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 功能描述：用户基本信息
 *
 * @author 刘豪
 * @date 2024/8/5 15:56
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("用户基本信息")
public class UserBasicInfoVo {
    /**
     * 客户姓名
     */
    @NotBlank(message = "name(用户姓名)不能为空")
    @ApiModelProperty("用户姓名")
    private String name;

    /**
     * 性别,男、女、未知
     */
    @ApiModelProperty("客户性别")
    private String gender;
    /**
     * 国籍，中国
     */
    @ApiModelProperty("客户国籍")
    private String nationality = "中国";

    /**
     * 证件类型，身份证、护照
     * ID_CARD("身份证"),
     * PASSPORT("护照");
     */
    @NotNull(message = "证件类型不能为空")
    @ApiModelProperty("客户证件类型,ID_CARD(身份证),PASSPORT(护照)")
    private CertificateType certificateType;

    /**
     * 证件号码，身份证号码
     */
    @NotBlank(message = "证件号码不能为空")
    @ApiModelProperty("客户证件号码")
    private String certificateNo;

    /**
     * 手机号码
     */
    @Length(min = 11, max = 11, message = "mobile(手机号码)长度不符合要求")
    @ApiModelProperty("注册手机号码")
    private String mobile;


    /**
     * 用户学历
     * DOCTOR("博士"),
     * MASTER("硕士"),
     * BACHELOR("本科"),
     * POST_SECONDARY("大专"),
     * HIGH("高中"),
     * SECONDARY("中专"),
     * JUNIOR_HIGH("初中"),
     * ELEMENTARY("小学"),
     * OTHER("其他");
     */
    @ApiModelProperty("用户学历:DOCTOR(博士),MASTER(硕士),BACHELOR(本科),POST_SECONDARY(大专),HIGH(高中),SECONDARY(中专),JUNIOR_HIGH(初中),ELEMENTARY(小学),OTHER(其他)")
    private CreditApplyEducationEnum educationEnum =   CreditApplyEducationEnum.OTHER;//user_apply_info

    /**
     * 邮箱
     */
//    @NotBlank(message = "email(邮箱)不能为空")
    @ApiModelProperty("邮箱 请满足如下正则^([a-z0-9A-Z]+[-|\\\\.]?)+[a-z0-9A-Z]@([a-z0-9A-Z]+(-[a-z0-9A-Z]+)?\\\\.)" +
            "+[a-zA-Z]{2,}")
//    @Pattern(regexp = "^([a-z0-9A-Z]+[-|\\.]?)+[a-z0-9A-Z]@([a-z0-9A-Z]+(-[a-z0-9A-Z]+)?\\.)+[a-zA-Z]{2,}$", message = "email(邮箱)不符合规范")
    private String email;  //user_apply_info

    /**
     * 婚姻状况
     */
    @ApiModelProperty("婚姻状况: MARRIAGED:已婚 UN_MARRIAGED 未婚 OTHERS-其他")
    private ApplyMarriageEnum marriageEnum = ApplyMarriageEnum.OTHERS; //user_apply_info

    /**
     * 收入下限，单位元
     */
    @ApiModelProperty("收入下限，单位元")
    @Min(value = 0, message = "收入下限不能小于0")
    private Integer incomeLowerLimit;

    /**
     * 收入上限，单位元
     */
    @ApiModelProperty("收入上限，单位元")
    @Min(value = 0, message = "收入上限不能小于0")
    private Integer incomeUpperLimit;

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

    @ApiModelProperty("当前工作单位")
    private String workCompanyName;

    @ApiModelProperty("居住地房产情况 自置、按揭、亲属楼宇、集体宿舍、租房、共有住宅、其他")
    private String residenceStatus;

    /**
     * 实名时间
     */
    @ApiModelProperty("实名时间")
    private Date realNameTime;


}