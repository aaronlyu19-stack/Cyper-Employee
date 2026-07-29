package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/6/26 8:21 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EquityContractInfo {

    @ApiModelProperty("协议链接")
    private String url;

    @ApiModelProperty("协议名称")
    private String contractName;
}
