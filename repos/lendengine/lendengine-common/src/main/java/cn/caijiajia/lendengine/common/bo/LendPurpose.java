package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "借款用途")
public class LendPurpose {

    @ApiModelProperty(value = "键")
    private String key;

    @ApiModelProperty(value = "值")
    private String label;
}
