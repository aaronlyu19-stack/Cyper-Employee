package cn.caijiajia.loancore.common.resp;

import cn.caijiajia.loancore.common.type.GuaranteeType;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 借据
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/15
 */
@Getter
@Setter
@ApiModel("借据")
public class LoanItem {

    /**
     * 客户编号
     */
    @ApiModelProperty(value = "客户编号")
    @JsonProperty
    private String uid;
    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    @JsonProperty
    private String billNo;
    /**
     * 外部业务订单号
     */
    @ApiModelProperty(value = "外部业务订单号")
    @JsonProperty
    private String exBizOrderId;
    /**
     * 产品代码
     */
    @ApiModelProperty(value = "产品代码")
    @JsonProperty
    private String productCd;
    /**
     * 资方
     */
    @ApiModelProperty(value = "资方")
    @JsonProperty
    private String bank;
    /**
     * 资金包
     */
    @ApiModelProperty(value = "资金包")
    @JsonProperty
    private String assetId;
    /**
     * 业务类型
     */
    @ApiModelProperty(value = "业务类型")
    @JsonProperty
    private String businessType;
    /**
     * 助贷主体
     */
    @ApiModelProperty(value = "助贷主体")
    @JsonProperty
    private String collaborativeEntity;
    /**
     * 借款卡ID
     */
    @ApiModelProperty(value = "借款卡ID")
    @JsonProperty
    private String bankCardId;
    /**
     * 贷款期数
     */
    @ApiModelProperty(value = "贷款期数")
    @JsonProperty
    private Integer loanTerm;
    /**
     * 贷款本金
     */
    @ApiModelProperty(value = "贷款本金")
    @JsonProperty
    private Integer loanPrin;
    /**
     * 还款方式
     */
    @ApiModelProperty(value = "还款方式 AP|等额本金 AI|等额本息 XF|等本等费 IF|先息后本 OT|一次性还本付息")
    @JsonProperty
    private String repayMethod;
    /**
     * 提款金额
     */
    @ApiModelProperty(value = "提款金额")
    @JsonProperty
    @Deprecated
    private Integer withdrawAmt;
    /**
     * 提取日期
     */
    @ApiModelProperty(value = "提取日期")
    @JsonProperty
    private Date withdrawDate;
    /**
     * 放款日期
     */
    @ApiModelProperty(value = "放款日期")
    @JsonProperty
    private Date lendingDate;
    /**
     * 到期日期
     */
    @ApiModelProperty(value = "到期日期")
    @JsonProperty
    private Date expireDate;
    /**
     * 请款时间
     */
    @ApiModelProperty(value = "请款时间")
    @JsonProperty
    private Date applyTime;
    /**
     * 订单状态
     *
     * @see cn.caijiajia.loancore.common.type.LoanStatus
     */
    @ApiModelProperty(value = "贷款状态")
    @JsonProperty
    private String loanStatus;

    /**
     * 担保类型
     */
    private GuaranteeType guarType;
    /**
     * 主担保机构
     */
    private String guarPartnerCd;
    /**
     * 提前结清减免金额
     */
    @ApiModelProperty(value = "提前结清减免金额")
    @JsonProperty
    private Integer settleReduceAmount;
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
     * 总调整金额
     */
    @ApiModelProperty("总调整金额")
    @JsonProperty
    private Integer adjustAmount;
    /**
     * 总调整本金
     */
    @ApiModelProperty("总调整本金")
    @JsonProperty
    private Integer adjustPrincipal;
    /**
     * 总调整利息
     */
    @ApiModelProperty("总调整利息")
    @JsonProperty
    private Integer adjustInterest;
    /**
     * 总调整担保费
     */
    @ApiModelProperty("总调整担保费")
    @JsonProperty
    private Integer adjustGuaranteeFee;
    /**
     * 总调整罚息
     */
    @ApiModelProperty("总调整罚息")
    @JsonProperty
    private Integer adjustPen;
    /**
     * 总调整滞纳金
     */
    @ApiModelProperty("总调整滞纳金")
    @JsonProperty
    private Integer adjustLateFee;
    /**
     * 总调整提前结清手续费
     */
    @ApiModelProperty("总调整提前结清手续费")
    @JsonProperty
    private Integer adjustPreFee;
    /**
     * 总调整复利
     */
    @ApiModelProperty("总调整复利")
    @JsonProperty
    private Integer adjustCompFee;
    /**
     * 总优惠金额
     */
    @ApiModelProperty("总优惠金额")
    @JsonProperty
    private Integer couponAmount;
    /**
     * 总优惠本金
     */
    @ApiModelProperty("总优惠本金")
    @JsonProperty
    private Integer couponPrincipal;
    /**
     * 总优惠利息
     */
    @ApiModelProperty("总优惠利息")
    @JsonProperty
    private Integer couponInterest;
    /**
     * 总优惠担保费
     */
    @ApiModelProperty("总优惠担保费")
    @JsonProperty
    private Integer couponGuaranteeFee;
    /**
     * 总返现金额
     */
    @ApiModelProperty("总返现金额")
    @JsonProperty
    private Integer rebateAmount;
    /**
     * 总返现还本金
     */
    @ApiModelProperty("总返现本金")
    @JsonProperty
    private Integer rebatePrincipal;
    /**
     * 总返现利息
     */
    @ApiModelProperty("总返现利息")
    @JsonProperty
    private Integer rebateInterest;
    /**
     * 总返现担保费
     */
    @ApiModelProperty("总返现担保费")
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
     * 总退货金额
     */
    @ApiModelProperty("总退货金额")
    @JsonProperty
    private Integer returnAmt;
    /**
     * 总已还金额
     */
    @ApiModelProperty("总已还金额")
    @JsonProperty
    private Integer paidAmount;
    /**
     * 总已还本金
     */
    @ApiModelProperty("总已还本金")
    @JsonProperty
    private Integer paidPrincipal;
    /**
     * 总已还利息
     */
    @ApiModelProperty("总已还利息")
    @JsonProperty
    private Integer paidInterest;
    /**
     * 总已还担保费
     */
    @ApiModelProperty("总已还担保费")
    @JsonProperty
    private Integer paidGuaranteeFee;
    /**
     * 总已还罚息
     */
    @ApiModelProperty("总已还罚息")
    @JsonProperty
    private Integer paidPen;
    /**
     * 总已还滞纳金
     */
    @ApiModelProperty("总已还滞纳金")
    @JsonProperty
    private Integer paidLateFee;
    /**
     * 总已还提前结清手续费
     */
    @ApiModelProperty("总已还提前结清手续费")
    @JsonProperty
    private Integer paidPreFee;
    /**
     * 总已还复利
     */
    @ApiModelProperty("总已还复利")
    @JsonProperty
    private Integer paidCompFee;
    /**
     * 总未还金额
     */
    @ApiModelProperty("总未还金额")
    @JsonProperty
    private Integer unpaidAmount;
    /**
     * 总未还本金
     */
    @ApiModelProperty("总未还本金")
    @JsonProperty
    private Integer unpaidPrincipal;
    /**
     * 总未还利息
     */
    @ApiModelProperty("总未还利息")
    @JsonProperty
    private Integer unpaidInterest;
    /**
     * 总未还担保费
     */
    @ApiModelProperty("总未还担保费")
    @JsonProperty
    private Integer unpaidGuaranteeFee;
    /**
     * 总未还罚息
     */
    @ApiModelProperty("总未还罚息")
    @JsonProperty
    private Integer unpaidPen;
    /**
     * 总未还滞纳金
     */
    @ApiModelProperty("总未还滞纳金")
    @JsonProperty
    private Integer unpaidLateFee;
    /**
     * 总未还提前结清手续费
     */
    @ApiModelProperty("总未还提前结清手续费")
    @JsonProperty
    private Integer unpaidPreFee;
    /**
     * 总未还复利
     */
    @ApiModelProperty("总未还复利")
    @JsonProperty
    private Integer unpaidCompFee;
    /**
     * 逾期状态(M0-M7)
     */
    @ApiModelProperty(value = "逾期状态(M0-M7)")
    @JsonProperty
    private String exceedStatus;
    /**
     * 日切逾期阶段
     */
    @ApiModelProperty("日切逾期阶段")
    @JsonProperty
    private String cutOverdueStage;
    /**
     * 逾期天数
     */
    @ApiModelProperty("逾期天数")
    @JsonProperty
    private Integer overdueDays;
    /**
     * 结清时间
     */
    @ApiModelProperty("结清时间")
    @JsonProperty
    private Date paidOutDate;
    /**
     * 借款时用户年化利率
     */
    @ApiModelProperty(value = "借款时用户年化利率")
    @JsonProperty
    private BigDecimal riskIntRate;
    /**
     * 订单年化利率
     */
    @ApiModelProperty(value = "订单年化利率")
    @JsonProperty
    private BigDecimal interestRate;
    /**
     * 罚息利率
     */
    @ApiModelProperty(value = "罚息利率")
    @JsonProperty
    private BigDecimal penRate;
    /**
     * 订单应退款金额
     */
    @ApiModelProperty(value = "订单应退款金额")
    @JsonProperty
    private Integer schRefundAmt;
    /**
     * 订单实际退款金额
     */
    @ApiModelProperty(value = "订单实际退款金额")
    @JsonProperty
    private Integer totRefundAmt;
    /**
     * 累计补偿退款金额
     */
    @ApiModelProperty(value = "累计补偿退款金额")
    @JsonProperty
    private Integer totCompensateRefund;
    /**
     * 订单是否退款标志
     */
    @ApiModelProperty(value = "订单是否退款标志")
    @JsonProperty
    private Boolean refund;
    /**
     * 优惠券,json格式
     */
    @ApiModelProperty(value = "优惠券信息")
    @JsonProperty
    private String couponInfo;
    /**
     * 订单渠道
     */
    @ApiModelProperty(value = "订单渠道")
    @JsonProperty
    private String channel;
    /**
     * 过程标类型
     */
    @ApiModelProperty(value = "过程标类型")
    @JsonProperty
    private String processTagType;
    /**
     * 过程标打标时间
     */
    @ApiModelProperty(value = "过程标打标时间")
    @JsonProperty
    private Date processTagTime;
    /**
     * 处理标类型
     */
    @ApiModelProperty(value = "处理标类型")
    @JsonProperty
    private String handleTagType;
    /**
     * 处理标打标时间
     */
    @ApiModelProperty(value = "处理标打标时间")
    @JsonProperty
    private Date handleTagTime;
    /**
     * 处理标出让机构
     */
    @ApiModelProperty(value = "处理标出让机构")
    @JsonProperty
    private String handleSoldTo;
    /**
     * 全额退货标识
     */
    @ApiModelProperty(value = "全额退货标识")
    @JsonProperty
    private String fullRefundInd;
    /**
     * 总可退金额
     * 总可退金额 = 已还利息+已还担保费+已还提前结清手续费+已还违约金+已还罚息-客户还款已退金额（补偿退款金额）-还款返现已退金额-优惠返现已退金额
     */
    @ApiModelProperty(value = "总可退金额")
    @JsonProperty
    private Integer totalRefundableAmt;

    /**
     * 还款返现可退金额
     * 还款返现可退金额 = Min(还款返现应退金额 - 还款返现已退金额,总可退金额)
     */
    @ApiModelProperty(value = "还款返现可退金额")
    @JsonProperty
    private Integer repayRefundableAmt;
    /**
     * 优惠返现可退金额
     * 优惠返现可退金额 = Min(优惠返现应退金额 - 优惠返现已退金额,总可退金额)
     */
    @ApiModelProperty(value = "优惠返现可退金额")
    @JsonProperty
    private Integer rebateRefundableAmt;
    /**
     * 担保机构全称
     */
    @ApiModelProperty(value = "担保机构全称")
    @JsonProperty
    private String guaranteeCompany;
    /**
     * 订单是否在贷标识
     * Y:是
     * N:否
     */
    @ApiModelProperty(value = "订单是否在贷标识")
    @JsonProperty
    private String isLending;
    /**
     * 还款计划列表
     */
    @ApiModelProperty("还款计划列表")
    @JsonProperty
    private List<TermItem> termList;

    /**
     * 是否为联合贷
     * Y:是
     * N:否
     */
    @ApiModelProperty(value = "是否为联合贷")
    @JsonProperty
    private String jointLoan;

    /**
     * 子借据信息
     */
    @ApiModelProperty("子借据信息")
    @JsonProperty
    private List<SubLoanItem> subLoanList;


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
