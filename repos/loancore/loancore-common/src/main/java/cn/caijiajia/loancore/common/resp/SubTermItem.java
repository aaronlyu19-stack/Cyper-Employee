package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * <pre>
 * 分期
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("分期")
public class SubTermItem {

    /**
     * 分期号
     */
    @ApiModelProperty("分期号")
    @JsonProperty
    private String termId;
    /**
     * 分期状态
     */
    @ApiModelProperty("分期状态")
    @JsonProperty
    private String termStatus;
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
     * 宽限日
     */
    @ApiModelProperty("宽限日")
    @JsonProperty
    private Date graceDate;
    /**
     * 结清时间
     */
    @ApiModelProperty("结清时间")
    @JsonProperty
    private Date paidOutTime;
    /**
     * 原始总金额
     */
    @ApiModelProperty("原始总金额")
    @JsonProperty
    private Integer originalTotalAmount;
    /**
     * 原始本金
     */
    @ApiModelProperty("原始本金")
    @JsonProperty
    private Integer originalPrincipal;
    /**
     * 原始利息
     */
    @ApiModelProperty("原始利息")
    @JsonProperty
    private Integer originalInterest;
    /**
     * 原始担保费
     */
    @ApiModelProperty("原始担保费")
    @JsonProperty
    private Integer originalGuaranteeFee;
    /**
     * 原始罚息
     */
    @ApiModelProperty("原始罚息")
    @JsonProperty
    private Integer originalPen;
    /**
     * 原始提前结清手续费
     */
    @ApiModelProperty("原始提前结清手续费")
    @JsonProperty
    private Integer originalPreFee;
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
     * 总应还提前结清手续费
     */
    @ApiModelProperty("总应还提前结清手续费")
    @JsonProperty
    private Integer scheduledPreFee;
    /**
     * 优惠总金额
     */
    @ApiModelProperty("优惠总金额")
    @JsonProperty
    private Integer couponAmount;
    /**
     * 优惠本金
     */
    @ApiModelProperty("优惠本金")
    @JsonProperty
    private Integer couponPrincipal;
    /**
     * 优惠利息
     */
    @ApiModelProperty("优惠利息")
    @JsonProperty
    private Integer couponInterest;
    /**
     * 优惠担保费
     */
    @ApiModelProperty("优惠担保费")
    @JsonProperty
    private Integer couponGuaranteeFee;
    /**
     * 调整总金额
     */
    @ApiModelProperty("调整总金额")
    @JsonProperty
    private Integer adjustAmount;
    /**
     * 调整本金
     */
    @ApiModelProperty("调整本金")
    @JsonProperty
    private Integer adjustPrincipal;
    /**
     * 调整利息
     */
    @ApiModelProperty("调整利息")
    @JsonProperty
    private Integer adjustInterest;
    /**
     * 调整担保费
     */
    @ApiModelProperty("调整担保费")
    @JsonProperty
    private Integer adjustGuaranteeFee;
    /**
     * 调整罚息
     */
    @ApiModelProperty("调整罚息")
    @JsonProperty
    private Integer adjustPen;
    /**
     * 调整提前结清手续费
     */
    @ApiModelProperty("调整提前结清手续费")
    @JsonProperty
    private Integer adjustPreFee;
    /**
     * 已还总金额
     */
    @ApiModelProperty("已还总金额")
    @JsonProperty
    private Integer paidAmount;
    /**
     * 已还本金
     */
    @ApiModelProperty("已还本金")
    @JsonProperty
    private Integer paidPrincipal;
    /**
     * 已还利息
     */
    @ApiModelProperty("已还利息")
    @JsonProperty
    private Integer paidInterest;
    /**
     * 已还担保费
     */
    @ApiModelProperty("已还担保费")
    @JsonProperty
    private Integer paidGuaranteeFee;
    /**
     * 已还罚息
     */
    @ApiModelProperty("已还罚息")
    @JsonProperty
    private Integer paidPen;
    /**
     * 已还提前结清手续费
     */
    @ApiModelProperty("已还提前结清手续费")
    @JsonProperty
    private Integer paidPreFee;
    /**
     * 未还总金额
     */
    @ApiModelProperty("未还总金额")
    @JsonProperty
    private Integer unpaidAmount;
    /**
     * 未还本金
     */
    @ApiModelProperty("未还本金")
    @JsonProperty
    private Integer unpaidPrincipal;
    /**
     * 未还利息
     */
    @ApiModelProperty("未还利息")
    @JsonProperty
    private Integer unpaidInterest;
    /**
     * 未还担保费
     */
    @ApiModelProperty("未还担保费")
    @JsonProperty
    private Integer unpaidGuaranteeFee;
    /**
     * 未还罚息
     */
    @ApiModelProperty("未还罚息")
    @JsonProperty
    private Integer unpaidPen;
    /**
     * 未还提前结清手续费
     */
    @ApiModelProperty("未还提前结清手续费")
    @JsonProperty
    private Integer unpaidPreFee;
}
