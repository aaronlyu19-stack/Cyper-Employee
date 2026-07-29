package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("申请步骤时间线")
public class ApplyTimeLineReq {

    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("步骤")
    private String step;
    @ApiModelProperty("申请步骤时间线")
    private Integer duration;
    @ApiModelProperty("创建时间")
    private Date createdAt;
}
