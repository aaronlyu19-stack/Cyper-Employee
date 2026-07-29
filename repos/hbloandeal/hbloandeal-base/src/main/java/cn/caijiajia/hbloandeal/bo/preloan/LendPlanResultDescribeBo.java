package cn.caijiajia.hbloandeal.bo.preloan;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 预借款结果页描述信息
 *
 * @author gyk
 * @date 2022/8/29 4:09 PM
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendPlanResultDescribeBo {

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty("描述")
    private String describe;

    @ApiModelProperty("全部借出描述")
    private String allLoanDescribe;

    @ApiModelProperty("资方描述")
    private String bankMsg;
}
