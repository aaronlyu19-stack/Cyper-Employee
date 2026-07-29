package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "极速借款金额")
public class ConvenientLendAmountInfo {

    @ApiModelProperty("借款金额描述")
    private String key;

    @ApiModelProperty("借款金额值")
    private Integer value;

    @ApiModelProperty("借款金额单位: 元")
    private String unit;

    @ApiModelProperty("借款金额单位: 客户端拿value根据该字段进行换算")
    private Integer minUnit;
}
