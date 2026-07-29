package cn.caijiajia.hbloandeal.lend.v3;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 轻资产提额降息信息
 *
 * @author sjh
 * @date 2021/8/25 3:44 PM
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RaiseWithReductionBo {

    @ApiModelProperty("降息前值")
    private Float previousRate;

    @ApiModelProperty("降息差值")
    private Float rateDifference;

    @ApiModelProperty("提额差值")
    private Integer raiseLimitDifference ;
}
