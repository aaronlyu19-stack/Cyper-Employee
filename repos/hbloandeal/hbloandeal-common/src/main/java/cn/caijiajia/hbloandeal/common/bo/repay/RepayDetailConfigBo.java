package cn.caijiajia.hbloandeal.common.bo.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * 功能描述：
 *
 * @author shijiahui
 * @date 2022/3/27
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayDetailConfigBo {
    @ApiModelProperty("本金")
    private String principal;

    @ApiModelProperty("利息")
    private String fee;

    @ApiModelProperty("违约金")
    private String lateFee;

    @ApiModelProperty("保费")
    private String warrantyFee;

    @ApiModelProperty("服务费")
    private String serviceFee;

    @ApiModelProperty("小计")
    private String totalAmount;

    @ApiModelProperty("已还")
    private String repayAmount;

    @ApiModelProperty("提现手续费")
    private String txnFee;
}
