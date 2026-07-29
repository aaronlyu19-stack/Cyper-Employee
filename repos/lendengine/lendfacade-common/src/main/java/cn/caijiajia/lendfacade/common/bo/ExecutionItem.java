package cn.caijiajia.lendfacade.common.bo;

import cn.caijiajia.lendfacade.common.constans.ExecutionItemType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zengxiaojie
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "补件项")
public class ExecutionItem {

    /**
     * 补件项
     */
    @ApiModelProperty(value = "补件项")
    private String code;

    /**
     * 补件类型
     *
     * @see ExecutionItemType
     */
    @ApiModelProperty(value = "补件类型，参见：ExecutionItemType")
    private String type;

    /**
     * 补件原因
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
