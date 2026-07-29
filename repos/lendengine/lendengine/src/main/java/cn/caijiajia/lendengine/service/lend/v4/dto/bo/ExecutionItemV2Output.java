package cn.caijiajia.lendengine.service.lend.v4.dto.bo;

import cn.caijiajia.lendengine.common.constant.ExecutionItemTypeV2;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author limingliang
 */
@Data
@ApiModel(value = "风险补件项")
public class ExecutionItemV2Output {

    @ApiModelProperty(value = "补件项")
    private String code;

    @ApiModelProperty(value = "补件类型")
    private ExecutionItemTypeV2 type;

    /**
     * 补件原因，例如：
     * 身份证补件时，此处传「身份证原因码」
     */
    @ApiModelProperty(value = "补件原因")
    private String reason;

}
