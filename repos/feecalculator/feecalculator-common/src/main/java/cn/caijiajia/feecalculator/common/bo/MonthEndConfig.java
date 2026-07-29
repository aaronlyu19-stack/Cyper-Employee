package cn.caijiajia.feecalculator.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * 月末配置
 * @author zhangxin
 * @date 2020-07-14 14:31
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class MonthEndConfig {

    @ApiModelProperty(value = "还款日类型")
    private String type;

    @ApiModelProperty(value = "放款日")
    private List<Integer> loanDay;

    @ApiModelProperty(value = "还款日")
    private Integer repayDay;
}
