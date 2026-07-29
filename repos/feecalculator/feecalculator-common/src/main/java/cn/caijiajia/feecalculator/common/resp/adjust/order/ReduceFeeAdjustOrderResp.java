package cn.caijiajia.feecalculator.common.resp.adjust.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author zhangxin
 * @date 2019-12-18 10:26
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReduceFeeAdjustOrderResp {

    @ApiModelProperty("订单列表")
    List<AdjustOrderCalculateResp> orderCalculateResps;
}
