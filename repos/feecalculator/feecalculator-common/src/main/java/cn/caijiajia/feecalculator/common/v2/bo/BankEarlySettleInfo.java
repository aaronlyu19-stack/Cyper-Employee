package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Map;

/**
 * 只有调/repayTrial时用
 *
 * @author zhangxin
 * @date 2020-08-10 10:40
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BankEarlySettleInfo {

    @ApiModelProperty("资方提前结清")
    private Boolean bankEarlySettle;

    @ApiModelProperty("资方提前结清收取金额")
    private Map<ComponentsEnum, Integer> bankAdjustedComponents;

}
