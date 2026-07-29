package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limingliang
 */
@Data
@ApiModel(value = "风险/资方补件项")
public class ExecutionItemV2 {

    @ApiModelProperty(value = "补件项")
    private String code;

    @ApiModelProperty(value = "补件类型，参考枚举：ExecutionItemTypeV2")
    private String type;

    /**
     * 补件原因，例如：
     * 身份证补件时，此处传「身份证原因码」
     */
    @ApiModelProperty(value = "补件原因")
    private String reason;

    /**
     * 补件来源
     * RISK(风险)|BANK(资方)
     */
    @ApiModelProperty(value = "补件来源：RISK(风险)|BANK(资方)")
    private String supplier;

}
