package cn.caijiajia.customercenter.base.req.customer;

import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.req.BaseReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 客户基本信息，一级和二级信息
 *
 * @author 林选伟
 * @date 2024/4/25 17:20
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomerCreateReq extends BaseReq {

    public CustomerCreateReq() {
    }

    @Builder
    public CustomerCreateReq(String uid, String customerNo, SceneEnum scene, String bizSerial, String channel, String reason,
                             boolean hasEnterprise, String name, String gender, String nationality, CertificateType certificateType,
                             String certificateNo, String nation, String birthday, String birthPlace, String identificationAddress,
                             String certificateValidFrom, String certificateValidTo, String issueGroup,
                             DataRecognitionType certificateRecognitionType, String certificateRecognitionSerial,
                             String faceIds, String certificateFrontId, String certificateBackId, String professionCode,
                             String mobileCode, String residenceStatus, String workCompanyName, Date realnameTime,
                             String mobile, String marriage, AcademicEnum academic, DegreeEnum degree, Integer incomeLowerLimit,
                             Integer incomeUpperLimit, String email, String wechatAccount, String alipayAccount,
                             String address, String province, String city, String countryTown, String longitude,
                             String latitude, List<CustomerContactForm> contactList, DataRecognitionType addressRecognitionType,
                             String addressRecognitionSerial) {
        super(uid, customerNo, scene, bizSerial, channel, reason);
        this.hasEnterprise = hasEnterprise;
        this.name = name;
        this.gender = gender;
        this.nationality = nationality;
        this.certificateType = certificateType;
        this.certificateNo = certificateNo;
        this.nation = nation;
        this.birthday = birthday;
        this.birthPlace = birthPlace;
        this.identificationAddress = identificationAddress;
        this.certificateValidFrom = certificateValidFrom;
        this.certificateValidTo = certificateValidTo;
        this.issueGroup = issueGroup;
        this.certificateRecognitionType = certificateRecognitionType;
        this.certificateRecognitionSerial = certificateRecognitionSerial;
        this.faceIds = faceIds;
        this.certificateFrontId = certificateFrontId;
        this.certificateBackId = certificateBackId;
        this.professionCode = professionCode;
        this.mobileCode = mobileCode;
        this.residenceStatus = residenceStatus;
        this.workCompanyName = workCompanyName;
        this.realnameTime = realnameTime;
        this.mobile = mobile;
        this.marriage = marriage;
        this.academic = academic;
        this.degree = degree;
        this.incomeLowerLimit = incomeLowerLimit;
        this.incomeUpperLimit = incomeUpperLimit;
        this.email = email;
        this.wechatAccount = wechatAccount;
        this.alipayAccount = alipayAccount;
        this.address = address;
        this.province = province;
        this.city = city;
        this.countryTown = countryTown;
        this.longitude = longitude;
        this.latitude = latitude;
        this.contactList = contactList;
        this.addressRecognitionType = addressRecognitionType;
        this.addressRecognitionSerial = addressRecognitionSerial;
    }

    /**
     * 是否为企业客户,默认为false
     */
    @ApiModelProperty("是否为企业客户")
    private boolean hasEnterprise;
    /**
     * 客户姓名
     */
    @NotBlank(message = "客户姓名不能为空")
    @ApiModelProperty("客户姓名")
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
     */
    @NotNull(message = "证件类型不能为空")
    @ApiModelProperty("客户证件类型")
    private CertificateType certificateType;

    /**
     * 证件号码，身份证号码
     */
    @NotBlank(message = "证件号码不能为空")
    @ApiModelProperty("客户证件号码")
    private String certificateNo;

    /**
     * 客户民族
     */
    @ApiModelProperty("客户民族")
    private String nation;

    /**
     * 出生日期，格式：1998-09-01
     */
    @ApiModelProperty("客户出生日期")
    private String birthday;
    /**
     * 籍贯
     */
    @ApiModelProperty("客户籍贯，出生地")
    private String birthPlace;
    /**
     * 身份证地址
     */
    @ApiModelProperty("身份证地址")
    private String identificationAddress;
    /**
     * 证件有效期开始
     */
    @ApiModelProperty("客户证件有效开始日期，格式为：YYYY.MM.dd")
    private String certificateValidFrom;
    /**
     * 证件有效期结束
     */
    @ApiModelProperty("客户证件结束日期，格式为：YYYY.MM.dd")
    private String certificateValidTo;
    /**
     * 发证机关
     */
    @ApiModelProperty("发证机关")
    private String issueGroup;

    /**
     * 证件识别类型
     */
    @ApiModelProperty("证件识别类型")
    private DataRecognitionType certificateRecognitionType;

    /**
     * 证件识别流水号
     */
    @ApiModelProperty("证件识别流水号")
    private String certificateRecognitionSerial;

    /**
     * 人脸id列表3~4张,多张用英文逗号分隔
     */
    @ApiModelProperty("人脸照片id，对应影像中心的id，不是oss索引噢")
    private String faceIds;
    /**
     * 证件最好正面影像id
     */
    @ApiModelProperty("证件正面影像id")
    private String certificateFrontId;
    /**
     * 证件最好反面影像id
     */
    @ApiModelProperty("证件反面影像id")
    private String certificateBackId;
    /**
     * 职业，国家机关、党群组织、企业、事业单位负责人 专业技术人员 办事人员和有关人员 商业、服务业人员 农、林、牧、渔、水利业生产人员
     * 生产、运输设备操作人员及有关人员 军人 不便分类的其他从业人员 未知
     */
    @ApiModelProperty("职业描述")
    private String professionCode;
    /**
     * 手机国际区号，中国:86
     */
    @ApiModelProperty("手机号国际区号")
    private String mobileCode = "86";
    /**
     * 居住状况：自置、按揭、亲属楼宇、集体宿舍、租房、共有住宅、其他
     */
    @ApiModelProperty("居住状况：自置、按揭、亲属楼宇、集体宿舍、租房、共有住宅、其他")
    private String residenceStatus;
    /**
     * 当前工作单位
     */
    @ApiModelProperty("当前工作单位")
    private String workCompanyName;

    /**
     * 实名时间：有值时创建待实名客户，否则创建实名客户
     */
    @ApiModelProperty("实名时间")
    private Date realnameTime;

    /**
     * 手机号码
     */
    @NotNull(message = "手机号码不能为空")
    @ApiModelProperty("手机号码")
    private String mobile;

    /**
     * 婚姻状态：未婚、已婚、其他
     */
    @ApiModelProperty("婚姻状态：未婚、已婚、其他")
    private String marriage;

    /**
     * 学历：小学、初中、高中（职高，高技、中专）、大专、本科、硕士研究生、博士研究生
     */
    @ApiModelProperty("学历：小学、初中、高中（职高，高技、中专）、大专、本科、硕士研究生、博士研究生")
    private AcademicEnum academic;

    /**
     * 学位信息:博士|硕士|学士
     */
    @ApiModelProperty("学位信息:博士|硕士|学士")
    private DegreeEnum degree;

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
     * 邮箱账号
     */
    @ApiModelProperty("邮箱账号")
    private String email;
    /**
     * 微信帐号
     */
    @ApiModelProperty("微信账号")
    private String wechatAccount;
    /**
     * 支付宝账号
     */
    @ApiModelProperty("支付宝账号")
    private String alipayAccount;

    /**
     * 进件LSB地址
     */
    @ApiModelProperty("进件LSB地址")
    private String address;
    /**
     * LBS（省）
     */
    @ApiModelProperty("进件LSB地址-省")
    private String province;
    /**
     * LBS（城市）
     */
    @ApiModelProperty("进件LSB地址-市")
    private String city;
    /**
     * LBS（地区）
     */
    @ApiModelProperty("进件LSB地址-区")
    private String countryTown;
    /**
     * LBS（经度）
     */
    @ApiModelProperty("进件LSB地址-经度")
    private String longitude;
    /**
     * LBS（纬度）
     */
    @ApiModelProperty("进件LSB地址-纬度")
    private String latitude;

    /**
     * 联系地址
     */
    @ApiModelProperty("联系地址")
    private String contactAddress;
    /**
     * 客户联系人列表
     */
    @ApiModelProperty("客户联系人")
    private List<CustomerContactForm> contactList;

    /**
     * 地址信息识别类型
     */
    @ApiModelProperty("地址信息识别类型")
    private DataRecognitionType addressRecognitionType;

    /**
     * 地址信息识别流水号
     */
    @ApiModelProperty("地址信息识别流水号")
    private String addressRecognitionSerial;

    /**
     * 实名时间：有值时创建待实名客户，否则创建实名客户
     */
    @ApiModelProperty("创建时间")
    private Date createdAt;

    /**
     * 实名时间：有值时创建待实名客户，否则创建实名客户
     */
    @ApiModelProperty("修改时间")
    private Date updatedAt;
}