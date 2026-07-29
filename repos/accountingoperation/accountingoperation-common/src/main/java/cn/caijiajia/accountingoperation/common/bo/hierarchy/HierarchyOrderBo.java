package cn.caijiajia.accountingoperation.common.bo.hierarchy;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuxinkai
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
public class HierarchyOrderBo implements Serializable {
    /**
     * 还款入账名称
     */
    @ApiModelProperty("还款入账名称")
    @JsonProperty(value = "value")
    private String hierarchyOrderName;

    /**
     * 还款入账编码
     */
    @ApiModelProperty("款入账编码")
    @JsonProperty(value = "key")
    private String hierarchyOrderCode;

}