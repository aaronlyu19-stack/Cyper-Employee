package cn.caijiajia.loancore.common.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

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
@ApiModel("分期")
public class TermItem {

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
     * 账期
     */
    @JsonProperty
    @ApiModelProperty(value = "账期")
    private String stmtNo;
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
     * 逾期状态
     */
    @JsonProperty
    @ApiModelProperty(value = "逾期状态")
    private String exceedStatus;
    /**
     * 逾期天数
     */
    @ApiModelProperty("逾期天数")
    @JsonProperty
    private Integer overdueDays;
    /**
     * 过程标类型
     */
    @JsonProperty
    @ApiModelProperty(value = "过程标类型")
    private String processTagType;
    /**
     * 过程标打标时间
     */
    @JsonProperty
    @ApiModelProperty(value = "过程标打标时间")
    private Date processTagTime;
    /**
     * 处理标类型
     */
    @JsonProperty
    @ApiModelProperty(value = "处理标类型")
    private String handleTagType;
    /**
     * 处理标打标时间
     */
    @JsonProperty
    @ApiModelProperty(value = "处理标打标时间")
    private Date handleTagTime;
    /**
     * 处理标出让机构
     */
    @JsonProperty
    @ApiModelProperty(value = "处理标出让机构")
    private String handleSoldTo;
    /**
     * 溢缴款
     */
    @JsonProperty
    @ApiModelProperty(value = "溢缴款")
    private Integer returnDepositBal;
    /**
     * 支付标识
     */
    @JsonProperty
    @ApiModelProperty(value = "支付标识")
    private String payFlag;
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
     * 原始滞纳金
     */
    @ApiModelProperty("原始滞纳金")
    @JsonProperty
    private Integer originalLateFee;
    /**
     * 原始提前结清手续费
     */
    @ApiModelProperty("原始提前结清手续费")
    @JsonProperty
    private Integer originalPreFee;
    /**
     * 原始复利
     */
    @ApiModelProperty("原始复利")
    @JsonProperty
    private Integer originalCompFee;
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
     * 调整滞纳金
     */
    @ApiModelProperty("调整滞纳金")
    @JsonProperty
    private Integer adjustLateFee;
    /**
     * 调整提前结清手续费
     */
    @ApiModelProperty("调整提前结清手续费")
    @JsonProperty
    private Integer adjustPreFee;
    /**
     * 调整复利
     */
    @ApiModelProperty("调整复利")
    @JsonProperty
    private Integer adjustCompFee;
    /**
     * 返现总金额
     */
    @ApiModelProperty("返现总金额")
    @JsonProperty
    private Integer rebateAmount;
    /**
     * 返现本金
     */
    @ApiModelProperty("返现本金")
    @JsonProperty
    private Integer rebatePrincipal;
    /**
     * 返现利息
     */
    @ApiModelProperty("返现利息")
    @JsonProperty
    private Integer rebateInterest;
    /**
     * 返现担保费
     */
    @ApiModelProperty("返现担保费")
    @JsonProperty
    private Integer rebateGuaranteeFee;
    /**
     * 返现提前结清手续费
     */
    @ApiModelProperty("返现提前结清手续费")
    @JsonProperty
    private Integer rebatePreFee;
    /**
     * 已返现总金额
     */
    @ApiModelProperty("已返现总金额")
    @JsonProperty
    private Integer rebatedAmount;
    /**
     * 已返现本金
     */
    @ApiModelProperty("已返现本金")
    @JsonProperty
    private Integer rebatedPrincipal;
    /**
     * 已返现利息
     */
    @ApiModelProperty("已返现利息")
    @JsonProperty
    private Integer rebatedInterest;
    /**
     * 已返现担保费
     */
    @ApiModelProperty("已返现担保费")
    @JsonProperty
    private Integer rebatedGuaranteeFee;
    /**
     * 已返现提前结清手续费
     */
    @ApiModelProperty("已返现提前结清手续费")
    @JsonProperty
    private Integer rebatedPreFee;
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
     * 已还滞纳金
     */
    @ApiModelProperty("已还滞纳金")
    @JsonProperty
    private Integer paidLateFee;
    /**
     * 已还提前结清手续费
     */
    @ApiModelProperty("已还提前结清手续费")
    @JsonProperty
    private Integer paidPreFee;
    /**
     * 已还复利
     */
    @ApiModelProperty("已还复利")
    @JsonProperty
    private Integer paidCompFee;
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
     * 未还滞纳金
     */
    @ApiModelProperty("未还滞纳金")
    @JsonProperty
    private Integer unpaidLateFee;
    /**
     * 未还提前结清手续费
     */
    @ApiModelProperty("未还提前结清手续费")
    @JsonProperty
    private Integer unpaidPreFee;
    /**
     * 未还复利
     */
    @ApiModelProperty("未还复利")
    @JsonProperty
    private Integer unpaidCompFee;

    /**
     * 代偿标识
     */
    @ApiModelProperty("代偿标识")
    @JsonProperty
    private String compensated;

    /**
     * 回购标识
     */
    @ApiModelProperty("回购标识")
    @JsonProperty
    private String buyback;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JsonProperty
    private Date createdAt;
    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    @JsonProperty
    private Date updatedAt;
}
