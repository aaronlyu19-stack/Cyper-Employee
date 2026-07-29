package cn.caijiajia.feecalculator.common.v2.bo;

/**
 * @author yinjiaqi
 * @Date 2020/5/15 17:22
 */

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class AccountConfig {

    @ApiModelProperty("用户账单制还款日")
    private Integer repayDay;

    private Integer outAccountDay;
}
