package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("hold账查询参数")
public class LendHoldConfigBaseReq {

    @ApiModelProperty(value = "资方id")
    private String assetProductId;

    @ApiModelProperty(value = "hold账开关")
    private String holdStatus;


    @ApiModelProperty(value = "查询页码")
    private int page;

    @ApiModelProperty(value = "页码资料数")
    private int pageSize;

    @ApiModelProperty(value = "hold类型")
    private String holeType;

    @ApiModelProperty(value = "请求来源")
    private String source;

}
