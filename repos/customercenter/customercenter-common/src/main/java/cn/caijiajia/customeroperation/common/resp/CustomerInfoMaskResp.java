package cn.caijiajia.customeroperation.common.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 客户脱敏信息响应
 *
 * @author 付晓飞
 * @date 2025/3/21 11:11
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerInfoMaskResp {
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
     * 客户年龄，身份证号为空时为0
     */
    @ApiModelProperty("客户年龄")
    private Integer age;

    /**
     * 身份证地址
     */
    @ApiModelProperty("身份证地址")
    private String identificationAddress;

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
     * 是否实名
     */
    @ApiModelProperty("是否实名")
    private Boolean realname;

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

    /**
     * 婚姻状态：未婚、已婚、其他
     */
    @ApiModelProperty("婚姻状态")
    private String marriage;

    /**
     * 邮箱账号
     */
    @ApiModelProperty("邮箱账号")
    private String email;

    /**
     * 最新绑定储蓄银行卡号
     */
    @ApiModelProperty("最新绑定储蓄银行卡号")
    private String lastCreditCardNo;

    /**
     * 银行卡信息
     */
    @ApiModelProperty("银行卡信息")
    private List<CardMaskDto> cardMaskDtos;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;
}
