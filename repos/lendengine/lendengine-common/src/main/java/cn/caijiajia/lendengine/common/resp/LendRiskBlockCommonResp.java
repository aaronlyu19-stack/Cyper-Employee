package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author limingliang
 */
@Data
@ApiModel("借款阻断响应")
public class LendRiskBlockCommonResp {

    /**
     * @see cn.caijiajia.lendengine.common.constant.LendRiskBlockType
     */
    @ApiModelProperty(value = "阻断类型，参考枚举：LendRiskBlockType")
    private String riskBlockType;

    @ApiModelProperty(value = "补件项列表")
    private List<ExecutionItemV2> executionItemV2List;

    @ApiModelProperty(value = "响应码，辅助前台选择提示话术")
    private String riskRespCode;
}
