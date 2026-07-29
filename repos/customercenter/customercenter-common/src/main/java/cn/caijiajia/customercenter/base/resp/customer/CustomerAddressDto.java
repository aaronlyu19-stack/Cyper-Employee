package cn.caijiajia.customercenter.base.resp.customer;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class CustomerAddressDto {

    private Long id;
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
     * 地址类型:申请LBS地址、借款LBS地址、户籍地址、工作单位地址、通讯地址、居住地址
     */
    @ApiModelProperty("地址类型:申请LBS地址、借款LBS地址、户籍地址、工作单位地址、通讯地址、居住地址")
    private String addressType;
    /**
     * 详细地址
     */
    @ApiModelProperty("详细地址")
    private String address;
    /**
     * 地址所在-省
     */
    @ApiModelProperty("地址所在-省")
    private String province;
    /**
     * 地址所在-市
     */
    @ApiModelProperty("地址所在-市")
    private String city;
    /**
     * 地址所在-区
     */
    @ApiModelProperty("地址所在-区")
    private String countryTown;
    /**
     * LBS（经度）
     */
    @ApiModelProperty("经度")
    private String longitude;
    /**
     * LBS（纬度）
     */
    @ApiModelProperty("纬度")
    private String latitude;

}
