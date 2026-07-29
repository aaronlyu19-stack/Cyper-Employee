package cn.caijiajia.feecalculator.common.resp.repay;

import cn.caijiajia.feecalculator.common.bo.RepaySplitDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2019/8/21 11:08
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RepaymentTrialResp {

    @ApiModelProperty(value = "总应还金额")
    private Integer totalAmount;

    @ApiModelProperty(value = "实际总应还金额，总应还金额-提前结清减免金额")
    private Integer realTotalAmount;

    @ApiModelProperty(value = "输入的期望还款金额")
    private Integer repayAmount;

    @ApiModelProperty(value = "订单应返现总金额")
    private Integer rebateAmount;

    @ApiModelProperty(value = "订单退款金额")
    private Integer refundAmount;

    @ApiModelProperty("还款明细")
    private List<RepaySplitDetail> repaySplitDetails;
}
