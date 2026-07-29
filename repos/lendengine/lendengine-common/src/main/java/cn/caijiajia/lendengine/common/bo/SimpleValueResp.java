package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 简单值对象
 *
 * @author bitkylin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "简单结果值")
public class SimpleValueResp {

    /**
     * 取值
     */
    @ApiModelProperty(value = "结果取值")
    private String value;

    /**
     * 取值的描述
     */
    @ApiModelProperty(value = "取值描述")
    private String caption;
}
