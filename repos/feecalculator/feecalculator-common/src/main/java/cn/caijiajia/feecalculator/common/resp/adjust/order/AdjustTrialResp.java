package cn.caijiajia.feecalculator.common.resp.adjust.order;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author zhangxin
 * @date 2020-05-15 11:18
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AdjustTrialResp {

    @ApiModelProperty("订单调账结果")
    private List<AdjustOrderCalculateResp> adjustOrderResps;
}
