package cn.caijiajia.loancore.common.req;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <pre>
 * 回灌还款分期
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("回灌还款分期")
@Accessors(chain = true)
public class RepayTermRecharge {

    /**
     * 分期号
     */
    @ApiModelProperty("分期号")
    @NotBlank(message = "分期号不能为空")
    @JsonProperty
    private Integer termNo;
    /**
     * 应还总金额
     */
    @ApiModelProperty("应还总金额")
    @NotNull(message = "应还总金额不能为空")
    @JsonProperty
    private Integer amount;
    /**
     * 还款总金额
     */
    @ApiModelProperty("还款总金额")
    @NotNull(message = "还款总金额不能为空")
    @JsonProperty
    private Integer repayAmount;
    /**
     * 应还本金
     */
    @ApiModelProperty("应还本金")
    @JsonProperty
    private Integer principal;
    /**
     * 还款本金
     */
    @ApiModelProperty("还款本金")
    @JsonProperty
    private Integer repayPrincipal;
    /**
     * 应还利息
     */
    @ApiModelProperty("应还利息")
    @JsonProperty
    private Integer interest;
    /**
     * 还款利息
     */
    @ApiModelProperty("还款利息")
    @JsonProperty
    private Integer repayInterest;
    /**
     * 应还保费
     */
    @ApiModelProperty("应还保费")
    @JsonProperty
    private Integer guaranteeFee;
    /**
     * 还款保费
     */
    @ApiModelProperty("还款保费")
    @JsonProperty
    private Integer repayGuaranteeFee;
    /**
     * 应还罚息
     */
    @ApiModelProperty("应还罚息")
    @JsonProperty
    private Integer pen;
    /**
     * 还款罚息
     */
    @ApiModelProperty("还款罚息")
    @JsonProperty
    private Integer repayPen;
    /**
     * 应还提前结清手续费
     */
    @ApiModelProperty("应还提前结清手续费")
    @JsonProperty
    private Integer preFee;
    /**
     * 还款提前结清手续费
     */
    @ApiModelProperty("还款提前结清手续费")
    @JsonProperty
    private Integer repayPreFee;
}
