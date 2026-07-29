package cn.caijiajia.feecalculator.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by wangzhiwei on 17/9/5.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("试算响应")
public class LendTrialResp {
    private Integer principal;
    @ApiModelProperty(hidden = true)
    private Integer totalAmt;
    private Integer stage;
    /**
     * 还款日期，同repayDate字段;
      */
    private Date repayDay;
    // 扣减优惠卡券之前的利息
    private Integer originalFee;
    /**
     * 保费
     */
    @ApiModelProperty("保费")
    private int warrantyFee;
    @ApiModelProperty("原始保费")
    private Integer originalWarrantyFee;
    /**
     * 银行利息
     */
    private Integer fee;

    /**
     * 轻资产月手续费率描述字段
     */
    private String feeRateDsp;

    private Integer originalPrincipal;

    public Integer getTotalAmt() {
        return principal + fee + warrantyFee;
    }

    /**
     * 实际用于计算的年化
     */
    private BigDecimal calculationIRR;

    /**
     * 原手续费字段，数值同fee字段，不再建议使用
     */
    @Deprecated
    public Integer getInterest() {
        return fee;
    }
}
