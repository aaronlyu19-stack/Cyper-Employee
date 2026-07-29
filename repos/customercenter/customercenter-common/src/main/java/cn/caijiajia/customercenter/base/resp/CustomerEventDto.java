package cn.caijiajia.customercenter.base.resp;

import cn.caijiajia.customercenter.base.enums.CustomerEventType;
import cn.caijiajia.customercenter.base.resp.customer.CustomerContactDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 客户事件
 * (如果需要最新消息，原则上从客户中心接口查询)
 *
 * @author 付晓飞
 * @date 2024/12/12 10:47
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerEventDto {

    /**
     * 用户uid
     */
    @ApiModelProperty("用户id")
    private String uid;

    /**
     * 渠道
     */
    @ApiModelProperty("渠道")
    private String channel;

    /**
     * 客户号
     */
    @ApiModelProperty(value = "客户号(非必传)")
    private String customerNo;

    /**
     * 事件时间
     */
    @ApiModelProperty("事件时间")
    private Date eventTime;

    /**
     * 事件流水号
     */
    @ApiModelProperty("事件流水号")
    private String eventSerial;

    /**
     * 消息唯一标识
     */
    @ApiModelProperty("消息唯一标识")
    private String msgId;

    /**
     * 事件类型
     */
    @ApiModelProperty("事件类型")
    private CustomerEventType eventType;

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
     * 籍贯
     */
    @ApiModelProperty("客户籍贯")
    private String birthPlace;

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
     * 职业，国家机关、党群组织、企业、事业单位负责人 专业技术人员 办事人员和有关人员 商业、服务业人员 农、林、牧、渔、水利业生产人员
     * 生产、运输设备操作人员及有关人员 军人 不便分类的其他从业人员 未知
     */
    @ApiModelProperty("职业描述")
    private String professionCode;

    /**
     * 最新联系手机，首次记录为注册手机
     */
    @ApiModelProperty("最新联系手机，首次记录为注册手机")
    private String mobile;

    /**
     * 学历
     */
    @ApiModelProperty("学历")
    private String academic;

    /**
     * 学位信息:博士|硕士|学士
     */
    @ApiModelProperty("最高学位信息")
    private String degree;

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
     * 婚姻状态：未婚、已婚、其他
     */
    @ApiModelProperty("婚姻状态：未婚、已婚、其他")
    private String marriage;

    /**
     * 邮箱账号
     */
    @ApiModelProperty("邮箱账号")
    private String email;

    /**
     * 申请地址细地址
     */
    @ApiModelProperty("最新申请地址详细地址")
    private String applyDetailAddress;

    /**
     * 借款居住地址细地址
     */
    @ApiModelProperty("最新借款居住地址详细地址")
    private String residenceDetailAddress;

    /**
     * 借款居住地址细地址
     */
    @ApiModelProperty("最新借款居住地址详细地址")
    private String lendResidenceDetailAddress;

    /**
     * 客户联系人信息
     */
    @ApiModelProperty("客户联系人信息")
    private List<CustomerContactDto> customerContactDtoList;

    /**
     * 操作人
     */
    @ApiModelProperty("操作人")
    private String operator;
}