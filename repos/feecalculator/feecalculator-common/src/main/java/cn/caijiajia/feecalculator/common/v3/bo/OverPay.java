package cn.caijiajia.feecalculator.common.v3.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @author zhangxin
 * @date 2020-12-03 10:05
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OverPay {

    @ApiModelProperty("可用金额")
    private Integer availableAmount;
}
