package cn.caijiajia.feecalculator.common.resp.adjust.order;

import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustComponentDetail;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustSubComponentDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @author zhangxin
 * @date 2019-07-16 19:54
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlanInfo {

    @ApiModelProperty("分期号")
    private String stagePlanNo;

    private List<AdjustComponentDetail> adjustComponentDetails;

    private List<AdjustSubComponentDetail> adjustSubComponentDetails;
}
