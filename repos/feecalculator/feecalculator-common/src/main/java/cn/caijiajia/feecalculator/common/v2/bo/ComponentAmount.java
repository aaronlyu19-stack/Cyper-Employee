package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author zhangxin
 * @date 2020-10-29 10:17
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ComponentAmount {

    @ApiModelProperty("成分金额")
    private Integer amount;

    @ApiModelProperty("成分剩余金额")
    private Integer leftAmount;

}
