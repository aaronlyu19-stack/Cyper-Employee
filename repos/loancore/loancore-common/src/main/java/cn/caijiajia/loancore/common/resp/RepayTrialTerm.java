package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <pre>
 * 试算还款分期
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("试算还款分期")
@Accessors(chain = true)
public class RepayTrialTerm {

    /**
     * 还款场景
     */
    @ApiModelProperty("还款场景")
    @JsonProperty
    private String repayScene;
    /**
     * 分期号
     */
    @ApiModelProperty("分期号")
    @JsonProperty
    private String termId;
    /**
     * 期数
     */
    @ApiModelProperty("期数")
    @JsonProperty
    private Integer termNo;
    /**
     * 还款日
     */
    @ApiModelProperty("还款日")
    @JsonProperty
    private Date repaymentDate;
    /**
     * 总应还金额
     */
    @ApiModelProperty("总应还金额")
    @JsonProperty
    private Integer scheduledAmount;
    /**
     * 总应还本金
     */
    @ApiModelProperty("总应还本金")
    @JsonProperty
    private Integer scheduledPrincipal;
    /**
     * 总应还利息
     */
    @ApiModelProperty("总应还利息")
    @JsonProperty
    private Integer scheduledInterest;
    /**
     * 总应还担保费
     */
    @ApiModelProperty("总应还担保费")
    @JsonProperty
    private Integer scheduledGuaranteeFee;
    /**
     * 总应还罚息
     */
    @ApiModelProperty("总应还罚息")
    @JsonProperty
    private Integer scheduledPen;
    /**
     * 总应还滞纳金
     */
    @ApiModelProperty("总应还滞纳金")
    @JsonProperty
    private Integer scheduledLateFee;
    /**
     * 总应还提前结清手续费
     */
    @ApiModelProperty("总应还提前结清手续费")
    @JsonProperty
    private Integer scheduledPreFee;
    /**
     * 总应还复利
     */
    @ApiModelProperty("总应还复利")
    @JsonProperty
    private Integer scheduledCompFee;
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
}
