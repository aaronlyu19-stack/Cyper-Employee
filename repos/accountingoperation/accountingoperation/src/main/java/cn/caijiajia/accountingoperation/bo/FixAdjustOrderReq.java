package cn.caijiajia.accountingoperation.bo;

import cn.caijiajia.loan.common.req.order.AccountAdjustOrderReq;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/10/31 5:39 PM
 */
public class FixAdjustOrderReq extends AccountAdjustOrderReq {

    @NotEmpty
    @ApiModelProperty("调账分期信息")
    private List<AdjustPlan> planSubWarrantyList;

    public static class AdjustPlan {

        @NotNull
        @ApiModelProperty("订单号或者分期号")
        private String stagePlanNo;

        @NotEmpty
        @ApiModelProperty("调整明细")
        private List<AdjustDetail> adjustDetails;

    }


}
