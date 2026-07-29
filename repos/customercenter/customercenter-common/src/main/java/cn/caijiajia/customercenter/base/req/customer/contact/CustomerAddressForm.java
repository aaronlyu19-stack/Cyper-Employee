package cn.caijiajia.customercenter.base.req.customer.contact;

import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.enums.DataRecognitionType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 客户地址表单
 *
 * @author 付晓飞
 * @date 2024/8/22 下午3:07
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@ApiModel("客户地址表单")
public class CustomerAddressForm {

    /**
     * 地址类型:申请LBS地址、借款LBS地址、户籍地址、工作单位地址、通讯地址、居住地址
     */
    @ApiModelProperty("地址类型:申请LBS地址、借款LBS地址、户籍地址、工作单位地址、通讯地址、居住地址")
    @NotNull(message = "地址类型不能为空")
    private CustomerAddressType addressType;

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
     * 详细地址
     */
    @ApiModelProperty("详细地址")
    @NotBlank(message = "详细地址不能为空")
    private String address;
    /**
     * 省
     */
    @ApiModelProperty("省")
    private String province;
    /**
     * 城市
     */
    @ApiModelProperty("市")
    private String city;
    /**
     * 地区
     */
    @ApiModelProperty("区")
    private String countryTown;

    /**
     * 经度
     */
    @ApiModelProperty("经度")
    private String longitude;

    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    private String latitude;

}
