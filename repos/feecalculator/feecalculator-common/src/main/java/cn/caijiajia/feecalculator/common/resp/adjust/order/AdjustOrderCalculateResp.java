package cn.caijiajia.feecalculator.common.resp.adjust.order;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustComponentDetail;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author zhangxin
 * @date 2019-07-16 14:36
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdjustOrderCalculateResp {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("订单是否需要调账")
    private Boolean needAdjust;

    @ApiModelProperty("可调账的分期信息")
    private List<PlanInfo> planInfos;



}
