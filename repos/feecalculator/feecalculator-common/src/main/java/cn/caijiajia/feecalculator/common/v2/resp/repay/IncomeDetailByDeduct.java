package cn.caijiajia.feecalculator.common.v2.resp.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2019/8/31 19:03
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IncomeDetailByDeduct {

    @ApiModelProperty("扣款流水号")
    private String incomeSerial;

    @ApiModelProperty("流水号，响应原样返回")
    private String bizSerial;

    @ApiModelProperty("本次扣款优惠券抵用金额")
    private Integer couponUseAmount;

    @ApiModelProperty("入账试算结果列表")
    private List<IncomeOrderTrial> incomeOrderTrials;

    private Integer incomeOrder;
}
