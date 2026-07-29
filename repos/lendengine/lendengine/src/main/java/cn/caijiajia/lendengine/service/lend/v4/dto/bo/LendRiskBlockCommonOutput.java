package cn.caijiajia.lendengine.service.lend.v4.dto.bo;

import cn.caijiajia.lendengine.common.bo.ExecutionItemV2;
import cn.caijiajia.lendengine.common.constant.LendRiskBlockType;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author limingliang
 */
@Data
@ApiModel("借款风险阻断响应")
public class LendRiskBlockCommonOutput {

    private LendRiskBlockType riskBlockType;

    @ApiModelProperty(value = "风险补件项列表")
    private List<ExecutionItemV2> executionItemV2List;

    @ApiModelProperty(value = "响应码，辅助前台选择提示话术")
    private String riskRespCode;

    @ApiModelProperty(value = "是否熔断")
    private Boolean fused;

    @ApiModelProperty(value = "原因描述")
    private String desc;

    public List<ExecutionItemV2> fetchExecutionItemV2List() {
        if (executionItemV2List == null) {
            executionItemV2List = Lists.newArrayList();
        }
        return executionItemV2List;
    }

}
