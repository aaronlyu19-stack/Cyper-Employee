package cn.caijiajia.customercenter.base.resp.customer;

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
public class CustomerMainDto {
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
     * 客户姓名
     */
    @ApiModelProperty("客户姓名")
    private String name;

    /**
     * 过滤后的客户姓名
     */
    @ApiModelProperty("过滤后的客户姓名")
    private String nameFiltered;
    /**
     * 性别,男、女、未知
     */
    @ApiModelProperty("客户性别")
    private String gender;
    /**
     * 国籍，中国
     */
    @ApiModelProperty("客户国籍")
    private String nationality;
    /**
     * 证件类型，身份证、护照
     */
    @ApiModelProperty("客户证件类型")
    private String certificateType;
    /**
     * 证件号码，身份证号码
     */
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
    @ApiModelProperty("客户籍贯")
    private String birthPlace;
    /**
     * 身份证地址（过滤后的数据）
     */
    @ApiModelProperty("身份证地址（过滤后的数据）")
    private String identificationAddress;

    /**
     * 身份证地址（原始数据）
     */
    @ApiModelProperty("身份证地址（原始数据）")
    private String originalIdentificationAddress;
    /**
     * 证件有效期开始
     */
    @ApiModelProperty("客户证件有效开始日期")
    private String certificateValidFrom;
    /**
     * 证件有效期结束
     */
    @ApiModelProperty("客户证件结束日期")
    private String certificateValidTo;
    /**
     * 发证机关
     */
    @ApiModelProperty("发证机关")
    private String issueGroup;
    /**
     * 人脸id列表3~4张,多张用英文逗号分隔
     */
    @ApiModelProperty("人脸照片id，对应影像中心的id，不是oss索引噢")
    private String faceIds;

    /**
     * 证件最好正面影像id
     */
    @ApiModelProperty("证件正面影像img_id")
    private String certificateFrontImgId;
    /**
     * 证件最好反面影像id
     */
    @ApiModelProperty("证件反面影像img_id")
    private String certificateBackImgId;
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
    private String mobileCode;
    /**
     * 最新联系手机，首次记录为注册手机
     */
    @ApiModelProperty("最新联系手机，首次记录为注册手机")
    private String latestMobile;

    /**
     * 最高学历
     */
    @ApiModelProperty("最高学历")
    private String highestAcademic;

    /**
     * 学位信息:博士|硕士|学士
     */
    @ApiModelProperty("最高学位信息")
    private String highestDegree;

    /**
     * 收入下限，单位元
     */
    @ApiModelProperty("收入下限，单位元")
    private Integer incomeLowerLimit;

    /**
     * 收入上限，单位元
     */
    @ApiModelProperty("收入上限，单位元")
    private Integer incomeUpperLimit;

    /**
     * 最新联系地址，首次记录为申请地址
     */
    @ApiModelProperty("最新联系地址，首次记录为申请地址")
    private String latestDetailAddress;

    /**
     * 居住状况：自置、按揭、亲属楼宇、集体宿舍、租房、共有住宅、其他
     */
    @ApiModelProperty("居住状况：自置、按揭、亲属楼宇、集体宿舍、租房、共有住宅、其他")
    private String residenceStatus;

    /**
     * 当前工作单位(过滤后的数据)
     */
    @ApiModelProperty("当前工作单位（过滤后的数据）")
    private String workCompanyName;

    /**
     * 当前工作单位(原始数据)
     */
    @ApiModelProperty("当前工作单位(原始数据)")
    private String originalWorkCompanyName;

    /**
     * 是否实名
     */
    @ApiModelProperty("是否实名")
    private Boolean realname;

    /**
     * 实名状态
     */
    @ApiModelProperty("实名状态")
    private String realnameStatus;

    /**
     * 是否死亡
     */
    @ApiModelProperty("是否死亡")
    private String hasDead;

    /**
     * 实名时间
     */
    @ApiModelProperty("实名时间")
    private Date realnameTime;

    /**
     * 客户状态（ACTIVE:正常、 CLOSED:注销、 BLOCKED:管制）
     */
    @ApiModelProperty("客户状态（ACTIVE:正常、 CLOSED:注销、 BLOCKED:管制）")
    private String status;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

    /**
     * 申请地址
     */
    @ApiModelProperty("最新申请地址，需要该数据请使用cn.caijiajia.customercenter.feignclient.CustomerFeignClient.queryInfo")
    private CustomerAddressDto applyAddress;

    /**
     * 居住地址
     */
    @ApiModelProperty("最新居住地址，需要该数据请使用cn.caijiajia.customercenter.feignclient.CustomerFeignClient.queryInfo")
    private CustomerAddressDto residenceAddress;

    /**
     * 婚姻状态：未婚、已婚、其他
     */
    @ApiModelProperty("婚姻状态：未婚、已婚、其他")
    private String marriage;

    /**
     * 邮箱账号
     */
    @ApiModelProperty("邮箱账号")
    private String email;

}
