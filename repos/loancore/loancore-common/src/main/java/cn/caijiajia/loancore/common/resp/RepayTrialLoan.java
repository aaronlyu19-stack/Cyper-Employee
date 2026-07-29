package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * <pre>
 * 试算还款订单
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/15
 */
@Getter
@Setter
@ApiModel("试算还款订单")
@Accessors(chain = true)
public class RepayTrialLoan {

    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @JsonProperty
    private String uid;
    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    @JsonProperty
    private String billNo;
    /**
     * 是否为联合贷
     * Y:是
     * N:否
     */
    @ApiModelProperty(value = "是否为联合贷")
    @JsonProperty
    private String jointLoan;

    /**
     * 还款总金额
     */
    @ApiModelProperty("还款总金额")
    @JsonProperty
    private Integer repayAmount;
    /**
     * 还款本金
     */
    @ApiModelProperty("还款本金")
    @JsonProperty
    private Integer repayPrincipal;
    /**
     * 还款利息
     */
    @ApiModelProperty("还款利息")
    @JsonProperty
    private Integer repayInterest;
    /**
     * 还款担保费
     */
    @ApiModelProperty("还款担保费")
    @JsonProperty
    private Integer repayGuaranteeFee;
    /**
     * 还款罚息
     */
    @ApiModelProperty("还款罚息")
    @JsonProperty
    private Integer repayPen;
    /**
     * 还款提前结清手续费
     */
    @ApiModelProperty("还款提前结清手续费")
    @JsonProperty
    private Integer repayPreFee;
    /**
     * 还款滞纳金
     */
    @ApiModelProperty("还款滞纳金")
    @JsonProperty
    private Integer repayLateFee;
    /**
     * 还款复利
     */
    @ApiModelProperty("还款复利")
    @JsonProperty
    private Integer repayCompFee;
    /**
     * 试算还款计划列表
     */
    @ApiModelProperty("试算还款计划列表")
    @JsonProperty
    private List<RepayTrialTerm> repayTrialTermList;
    /**
     * 试算还款计划列表
     */
    @ApiModelProperty("联合贷子借据试算")
    @JsonProperty
    private List<SubRepayTrialLoan> subRepayTrialLoanList;
}
