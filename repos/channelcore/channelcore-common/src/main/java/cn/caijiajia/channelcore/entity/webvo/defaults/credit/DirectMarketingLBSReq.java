package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 地推lbs信息
 * @author j_gong
 * @date 2018/7/3 下午4:30
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("申请步骤 LBS信息")
public class DirectMarketingLBSReq {
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("lawId")

    private String lawId;
    //步骤
    @ApiModelProperty("步骤")
    private String step;
    //经度
    @ApiModelProperty("/经度")
    private String longitude;

    //纬度
    @ApiModelProperty("纬度")
    private String latitude;
    @ApiModelProperty("时间")
    private Date date;
}
