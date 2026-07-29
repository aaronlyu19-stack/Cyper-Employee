package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("定位信息")
public class LBSInfoReq {

    @ApiModelProperty("经度")
    private String meridian;//user_apply_info

    @ApiModelProperty("纬度")
    private String parallel;

    /**
     * 省
     */
    @ApiModelProperty("省")
    private String province;

    /**
     * 市
     */
    @ApiModelProperty("市")
    private String city;//user_apply_info

    /**
     * 区
     */
    @ApiModelProperty("区")
    private String countryTown;//user_apply_info

    /**
     * ip
     */
    @ApiModelProperty("ip")
    private String ip;//user_apply_info

    /**
     * 详细地址
     */
    @ApiModelProperty("详细地址")
    private String detailAddress;//user_apply_info

}
