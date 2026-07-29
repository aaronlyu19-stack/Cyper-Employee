package cn.caijiajia.customercenter.base.req.customer.property;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * 客户车辆信息
 *
 * @author 黄士民
 * @date 2024/5/24 14:14
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerVehicleInfoForm {

    @ApiModelProperty("所有人姓名")
    private String ownerName;

    @ApiModelProperty("行驶证住址")
    private String drivingLicenseAddress;

    @ApiModelProperty("车辆类型")
    private String vehicleType;

    @ApiModelProperty("使用性质")
    private String useCharacter;

    @ApiModelProperty("车辆品牌")
    private String vehicleModel;

    @ApiModelProperty("车辆识别代号")
    private String vehicleIdentificationNumber;

    @ApiModelProperty("发动机号码")
    private String engineNo;

    @ApiModelProperty("车牌号")
    private String vehicleNo;

    @ApiModelProperty("行驶证注册时间 yyyy-MM-dd")
    private Date registerDate;

    @ApiModelProperty("驾驶证发证日期")
    private String issueDate;

    @ApiModelProperty("校验有效期至")
    private String testValid;

    @ApiModelProperty("检验记录")
    private String testRecord;

    @ApiModelProperty("驾驶证档案编号")
    private String fileNumber;

    @ApiModelProperty("驾照类型")
    private String personNumber;

    @ApiModelProperty("备注")
    private String remarks;

    @ApiModelProperty("行驶里程")
    private Integer mile;

    @ApiModelProperty("车辆价值（分）")
    private Integer vehicleValue;

    @ApiModelProperty("行驶证首页影像id")
    private String licenseImgFrontId;

    @ApiModelProperty("行驶证尾页影像id")
    private String licenseImgBackId;

    @ApiModelProperty("资产维护时间")
    private Date assetMainTime;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date updatedAt;

}
