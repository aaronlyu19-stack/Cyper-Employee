package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * @author zhangxin
 * @date 2019-09-03 10:23
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RepayTrialOrderBo {

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("账期")
    private String billCycle;

    private String stagePlanNo;

    private Date repaymentDate;

    @ApiModelProperty("还款金额计算规则")
    private RepayTrialConfigsV2 repayTrialConfigsV2;

    private List<RepayTrialPlanBo> repayTrialPlanBoList;

    @ApiModelProperty("是否是提前结清")
    private Boolean isEarlySettle;

}
