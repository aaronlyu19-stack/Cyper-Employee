package cn.caijiajia.feecalculator.common.v2.resp.repay;

import cn.caijiajia.feecalculator.common.v2.bo.PayOffOrderBo;
import cn.caijiajia.feecalculator.common.v2.bo.PayOffPlanBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2019/8/29 11:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IncomeTrialRespV2 {

    @ApiModelProperty("入账详情")
    private List<IncomeDetailByDeduct> incomeDetailByDeducts;

    @ApiModelProperty("还款日期")
    private Date repayDate;

    @ApiModelProperty("订单总调减金额")
    private Integer reduceValue;

    @ApiModelProperty("本次入账结清的订单")
    private List<PayOffOrderBo> payOffOrderBoList;

    @ApiModelProperty("本次入账结清的分期号")
    private List<PayOffPlanBo> payOffStagePlanNoList;

}
