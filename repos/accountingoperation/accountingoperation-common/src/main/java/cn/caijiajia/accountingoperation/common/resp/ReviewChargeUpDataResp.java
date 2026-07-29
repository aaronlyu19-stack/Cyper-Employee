package cn.caijiajia.accountingoperation.common.resp;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel
public class ReviewChargeUpDataResp {
    @ApiModelProperty("差异的条数")
    private int differentCount;
    @ApiModelProperty("相同的条数")
    private int sameCount;
    @ApiModelProperty("差异详情")
    private Map<String, String> differentMap;
}
