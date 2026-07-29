package cn.caijiajia.hbloandeal.common.bo.repay;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 借款详情页，轻资产展示费项
 *
 * @author 黄昊
 * @date 2024/9/6 10:29 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayDetailConfigV2Bo {

    @ApiModelProperty("本金")
    private String principal;

    @ApiModelProperty("利息")
    private String fee;

    @ApiModelProperty("担保费")
    private String warrantyFee;

    @ApiModelProperty("罚息")
    private String interest;

    @ApiModelProperty("滞纳金")
    private String lateFee;

    @ApiModelProperty("提前结清手续费")
    private String earlySettleFee;

    @ApiModelProperty("复利")
    private String compoundInterest;

    @ApiModelProperty("服务费")
    private String merchantFee;

    @ApiModelProperty("手续费")
    private String txnFee;

    @ApiModelProperty("已还金")
    private String paidAmt;

    @ApiModelProperty("amc")
    private String amcFee;

}
