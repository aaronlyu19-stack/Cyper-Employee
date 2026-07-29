package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 轻资产分期计划对象
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class TrialPlanLightAssetDetail {

    @ApiModelProperty("本金")
    protected Integer principal;

    @ApiModelProperty("实际利息")
    protected Integer interest;

    @ApiModelProperty("保费")
    private Integer warrantyFee;

    @ApiModelProperty("期数")
    protected Integer stageNo;

    @ApiModelProperty("应还款日")
    protected Date repaymentDate;

    @ApiModelProperty("降息金额")
    private Integer cutInterestRates;

    @ApiModelProperty("服务费")
    private Integer merchantFee;

    @ApiModelProperty("AMC费用")
    private Integer amcFee;

    // 总应还金额
    public Integer getTotalAmount() {
        return IntegerUtil.add(principal, interest, warrantyFee, merchantFee,amcFee);
    }

}
