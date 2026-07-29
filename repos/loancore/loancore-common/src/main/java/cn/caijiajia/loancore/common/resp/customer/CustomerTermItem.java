package cn.caijiajia.loancore.common.resp.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @author zfl
 * @date 2025/3/26 21:20
 */
@Getter
@Setter
@ApiModel("对客分期")
@Accessors(chain = true)
public class CustomerTermItem {
    @ApiModelProperty(value = "期供唯一标识")
    private String termId;

    @ApiModelProperty(value = "机构编码")
    private String org;

    @ApiModelProperty(value = "客户全局唯一标识")
    private String uid;

    @ApiModelProperty(value = "借据编号")
    private String billNo;

    @ApiModelProperty(value = "账期编号")
    private String stmtNo;

    @ApiModelProperty(value = "产品代码")
    private String productCd;

    @ApiModelProperty(value = "子产品代码")
    private String productSubCd;

    @ApiModelProperty(value = "当前期数")
    private Integer termNo;
    //endregion

    //region 时间参数
    @ApiModelProperty(value = "到期还款日")
    private Date pmtDueDate;

    @ApiModelProperty(value = "宽限期")
    private Date graceDate;

    @ApiModelProperty(value = "结清时间")
    private Date paidOutTime;

    @ApiModelProperty(value = "业务日期")
    private Date setupDate;

    @ApiModelProperty(value = "出账日期")
    private Date outAccountAt;

    @ApiModelProperty(value = "上次出息时间")
    private Date lastPenAt;
    //endregion

    //region 金额信息（单位：分）
    @ApiModelProperty(value = "放款原始本金")
    private Integer origSchdPrin;

    @ApiModelProperty(value = "放款原始利息")
    private Integer origSchdInt;

    @ApiModelProperty(value = "放款原始担保费")
    private Integer origSchdGuarFee;

    @ApiModelProperty(value = "原始罚息")
    private Integer origSchdPen;

    @ApiModelProperty(value = "原始提前结清手续费")
    private Integer origSchdPreFee;

    @ApiModelProperty(value = "放款原始总应收")
    private Integer origSchdAmt;

    @ApiModelProperty(value = "应还本金")
    private Integer schdTotalPrin;

    @ApiModelProperty(value = "应还利息")
    private Integer schdTotalInt;

    @ApiModelProperty(value = "应还担保费")
    private Integer schdTotalGuarFee;

    @ApiModelProperty(value = "应还罚息")
    private Integer schdTotalPen;

    @ApiModelProperty(value = "应还提前结清手续费")
    private Integer schdTotalPreFee;

    @ApiModelProperty(value = "应还总金额")
    private Integer schdTotalAmt;

    @ApiModelProperty(value = "本金调整金额")
    private Integer adjPrin;

    @ApiModelProperty(value = "利息调整金额")
    private Integer adjInt;

    @ApiModelProperty(value = "担保费调整金额")
    private Integer adjGuarFee;

    @ApiModelProperty(value = "罚息调整金额")
    private Integer adjPen;

    @ApiModelProperty(value = "调整提前结清手续费")
    private Integer adjPreFee;

    @ApiModelProperty(value = "调整总金额")
    private Integer adjAmt;

    @ApiModelProperty(value = "优惠本金")
    private Integer coupPrin;

    @ApiModelProperty(value = "优惠利息")
    private Integer coupInt;

    @ApiModelProperty(value = "优惠担保费")
    private Integer coupGuarFee;

    @ApiModelProperty(value = "优惠总金额")
    private Integer coupAmt;

    @ApiModelProperty(value = "已还本金")
    private Integer paidPrin;

    @ApiModelProperty(value = "已还利息")
    private Integer paidInt;

    @ApiModelProperty(value = "已还罚息")
    private Integer paidPen;

    @ApiModelProperty(value = "已还担保费")
    private Integer paidGuaranteeFee;

    @ApiModelProperty(value = "已还提前结清手续费")
    private Integer paidPreFee;

    @ApiModelProperty(value = "已还总金额")
    private Integer paidAmt;

    @ApiModelProperty(value = "未还本金")
    private Integer unpaidPrin;

    @ApiModelProperty(value = "未还利息")
    private Integer unpaidInt;

    @ApiModelProperty(value = "未还担保费")
    private Integer unpaidGuarFee;

    @ApiModelProperty(value = "未还罚息")
    private Integer unpaidPen;

    @ApiModelProperty(value = "未还提前结清手续费")
    private Integer unpaidPreFee;

    @ApiModelProperty(value = "未还总金额")
    private Integer unpaidAmt;
    //endregion

    //region 状态信息
    @ApiModelProperty(value = "期供状态（ACTIVE/CLOSED/OVERDUE）")
    private String termStatus;

    @ApiModelProperty(value = "还款方式（EQUAL_INSTALLMENT等）")
    private String deductType;

    @ApiModelProperty(value = "逾期阶段")
    private String overdueStage;

    @ApiModelProperty(value = "历史最大逾期阶段")
    private String hstMaxOverdueStage;

    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDays;

    @ApiModelProperty(value = "历史最大逾期天数")
    private Integer hstMaxOverdueDays;

    @ApiModelProperty(value = "当期退货利息")
    private Integer refundInt;

    @ApiModelProperty(value = "当期退货本金")
    private Integer refundPrin;

    @ApiModelProperty(value = "当期退货担保费")
    private Integer refundGuarFee;

    @ApiModelProperty(value = "退货溢缴款")
    private Integer returnDepositBal;

    @ApiModelProperty(value = "是否出账（Y/N）")
    private String outAccount;

    @ApiModelProperty(value = "扣款中标识（Y/N）")
    private String deductFlag;

    @ApiModelProperty(value = "是否代偿（Y/N）")
    private String compensated;

    @ApiModelProperty(value = "资金方编码")
    private String bank;

    @ApiModelProperty(value = "资产唯一编码")
    private String assetId;
}
