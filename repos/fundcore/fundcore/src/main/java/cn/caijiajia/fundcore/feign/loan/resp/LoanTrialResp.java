package cn.caijiajia.fundcore.feign.loan.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Name: LoanTrialResp<br>
 * Date: 2018/8/29<br>
 * Time: 下午2:27<br>
 *
 * @author yaocheng
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("试算响应")
public class LoanTrialResp {


    /**
     * 手续费率;
     * 实际使用的手续费率
     */
    @ApiModelProperty("手续费率;实际使用的手续费率")
    private BigDecimal feeRate;
    /**
     * 手续费率;(不带固定费率券的
     */
    @ApiModelProperty("手续费率;(不带固定费率券的")
    private BigDecimal originFeeRate;


    /**
     * 算息方式;
     */
    @ApiModelProperty("算息方式;")
    private CalculationMethodEnum calculationMethod;


    /**
     * 年化费率;
     * 实际用于试算的年化费率 e.g. 23.99 in 上海银行 v2
     */
    @ApiModelProperty("年化费率;")
    private BigDecimal calculationIRR;


    /**
     * 用户年化;用户的年化费率
     */
    @ApiModelProperty("用户年化;用户的年化费率")
    private BigDecimal customerIRR;


    /**
     * 总抵扣金额;优惠券的总抵扣金额
     */
    @ApiModelProperty("总抵扣金额;优惠券的总抵扣金额")
    private Integer discountAmount;


    /**
     * 试算分期;
     */
    @ApiModelProperty("试算分期")
    private List<LendTrialResp> trialPlans;

    @ApiModelProperty("账单日期相关")
    private BillDateResp billDateResp;

    @Data
    public static class BillDateResp {
        @ApiModelProperty("出账日")
        private Date outAccountDate;
        @ApiModelProperty("还款日")
        private Date repaymentDate;
    }


}