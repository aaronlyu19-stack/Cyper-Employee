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
public class CustomerVehicleDto {

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private String uid;
    /**
     * 渠道:对应applycenter.apply_channel_dict表提供的API渠道sub_channel字段
     */
    @ApiModelProperty("渠道")
    private String channel;

    /**
     * 所有人姓名
     */
    @ApiModelProperty("所有人姓名")
    private String ownerName;

    /**
     * 行驶证住址
     */
    @ApiModelProperty("行驶证住址")
    private String drivingLicenseAddress;

    /**
     * 车辆类型
     */
    @ApiModelProperty("车辆类型")
    private String vehicleType;

    /**
     * 使用性质
     */
    @ApiModelProperty("使用性质")
    private String useCharacter;

    /**
     * 车辆品牌
     */
    @ApiModelProperty("车辆品牌")
    private String vehicleModel;

    /**
     * 车辆识别代号
     */
    @ApiModelProperty("车辆识别代号")
    private String vehicleIdentificationNumber;

    /**
     * 发动机号码
     */
    @ApiModelProperty("发动机号码")
    private String engineNo;

    /**
     * 行驶证注册时间 yyyy-MM-dd
     */
    @ApiModelProperty("行驶证注册时间 yyyy-MM-dd")
    private String registerDate;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remarks;

    /**
     * 车牌号
     */
    @ApiModelProperty("车牌号")
    private String vehicleNo;
    /**
     * 行驶里程
     */
    @ApiModelProperty("行驶里程")
    private Integer mile;
    /**
     * 车辆价值（分）
     */
    @ApiModelProperty("车辆价值（分）")
    private Integer vehicleValue;
    /**
     * 行驶证首页影像id
     */
    @ApiModelProperty("行驶证首页影像id")
    private String licenseImgFrontId;

    /**
     * 行驶证尾页影像id
     */
    @ApiModelProperty("行驶证尾页影像id")
    private String licenseImgBackId;
    /**
     * 创建日期
     */
    @ApiModelProperty("创建时间")
    private Date createdAt;
    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private Date updatedAt;

}
