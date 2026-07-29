package cn.caijiajia.fundcore.feign.loan.resp;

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
    /**
     * 原手续费字段，数值同fee字段，不再建议使用
     */
    @ApiModelProperty(hidden = true)
    @Deprecated
    private Integer interest;
    private Integer totalAmt;
    private Integer stage;
    /**
     * 建议使用repayDay字段
     */
    @Deprecated
    private String repayDate;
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
     * 年化费率;
     * 实际用于试算的年化费率 e.g. 23.99 in 上海银行 v2
     */
    @Deprecated
    @ApiModelProperty("实际年化费率")
    private BigDecimal calculationIRR;

    /**
     * 老的计算方法出的费率
     */
    private Integer originalPrincipal;

    public Integer getTotalAmt() {
        return principal + fee + warrantyFee;
    }

    @Deprecated
    public Integer getInterest() {
        return fee;
    }
}
