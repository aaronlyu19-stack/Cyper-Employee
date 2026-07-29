package cn.caijiajia.customeroperation.common.resp.view;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 功能: 地址信息视图响应
 *
 * @author 刘豪
 * @date 2025/12/4
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerAddressViewVo {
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

    @ApiModelProperty("创建时间")
    private Date createdAt;

}
