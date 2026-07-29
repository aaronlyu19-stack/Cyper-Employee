package cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2;

import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 还款入账请求
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/2
 */
@ApiModel(value = "还款入账请求")
public class PackageRepayIncome implements Serializable {

    private static final long serialVersionUID = 8240446161269445394L;
    /**
     * 还款总金额
     */
    @ApiModelProperty("还款总金额")
    @NotNull(message = "还款总金额不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "还款总金额必须大于0")
    @JsonProperty
    private Integer totalAmount;
    /**
     * 可用溢缴金额
     */
    @ApiModelProperty("可用溢缴金额")
    @JsonProperty
    private Integer overPayAmount;
    /**
     * 优惠券信息
     */
    @ApiModelProperty("优惠券信息")
    @JsonProperty
    private RepayCoupon repayCoupon;
    /**
     * 还款账期
     */
    @ApiModelProperty("还款账期")
    @JsonProperty
    private List<String> repayStmts;
    /**
     * 还款订单信息
     */
    @ApiModelProperty("还款订单信息")
    @JsonProperty
    private List<RepayLoanInfo> repayLoanInfos;
    /**
     * 扣款入账明细
     */
    @ApiModelProperty("扣款入账明细")
    @NotNull(message = "扣款入账明细不能为空")
    @Valid
    @JsonProperty
    private List<IncomeDetail> incomeDetails;

    public Integer getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Integer totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<IncomeDetail> getIncomeDetails() {
        return incomeDetails;
    }

    public void setIncomeDetails(List<IncomeDetail> incomeDetails) {
        this.incomeDetails = incomeDetails;
    }

    public Integer getOverPayAmount() {
        return overPayAmount;
    }

    public void setOverPayAmount(Integer overPayAmount) {
        this.overPayAmount = overPayAmount;
    }

    public List<String> getRepayStmts() {
        return repayStmts;
    }

    public void setRepayStmts(List<String> repayStmts) {
        this.repayStmts = repayStmts;
    }

    public List<RepayLoanInfo> getRepayLoanInfos() {
        return repayLoanInfos;
    }

    public void setRepayLoanInfos(List<RepayLoanInfo> repayLoanInfos) {
        this.repayLoanInfos = repayLoanInfos;
    }

    public RepayCoupon getRepayCoupon() {
        return repayCoupon;
    }

    public void setRepayCoupon(RepayCoupon repayCoupon) {
        this.repayCoupon = repayCoupon;
    }
}
