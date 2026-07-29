package cn.caijiajia.feecalculator.common.resp.adjust.order;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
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
public class AdjustOrderV1Resp {
  @NotNull
  @ApiModelProperty("调账方向，DOWN:调减；UP：调增")
  private DirectionEnum direction;

  @NotNull
  @ApiModelProperty("调整金额")
  private Integer amount;

  @NotNull
  @Valid
  @ApiModelProperty("订单结果")
  private List<OrderInfoV1Res> orderInfoV1Res;


  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  public static class OrderInfoV1Res {
    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("可调账的分期信息")
    private List<PlanInfo> planInfo;
  }

}
