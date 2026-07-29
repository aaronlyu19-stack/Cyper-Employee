package cn.caijiajia.loancore.common.resp.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @author zfl
 * @date 2025/3/21 18:37
 */
@Getter
@Setter
@ApiModel("对客子分期")
@Accessors(chain = true)
public class CustomerSubTermItem {
    /**
     * 客户编号
     */
    @ApiModelProperty(value = "业务客户唯一编号")
    private String uid;

    /**
     * 借据期供编号
     */
    @ApiModelProperty(value = "借款期供唯一标识符")
    private String termId;

    /**
     * 借据编号
     */
    @ApiModelProperty(value = "子借款协议唯一标识")
    private String subBillNo;

    /**
     * 主借据编号
     */
    @ApiModelProperty(value = "主借款协议关联编号")
    private String mainBillNo;

    /**
     * 期数
     */
    @ApiModelProperty(value = "当前还款期号（从1开始）")
    private Integer termNo;

    /**
     * 到期还款日
     */
    @ApiModelProperty(value = "计划还款截止日期")
    private Date pmtDueDate;

    /**
     * 宽限期
     */
    @ApiModelProperty(value = "宽限期天数（例如3天）")
    private Date graceDate;

    /**
     * 期供状态
     */
    @ApiModelProperty(value = "期供状态（PREPAYMENT/REPAYMENT_SUCCESS/OVERDUE）")
    private String termStatus;

    // 原始金额字段（单位：分）
    @ApiModelProperty(value = "原始计划本金金额")
    private Integer origSchdPrin;

    @ApiModelProperty(value = "原始计划利息金额")
    private Integer origSchdInt;

    @ApiModelProperty(value = "原始计划担保费金额")
    private Integer origSchdGuarFee;

    @ApiModelProperty(value = "原始计划罚息金额")
    private Integer origSchdPen;

    @ApiModelProperty(value = "原始计划提前结清手续费")
    private Integer origSchdPreFee;

    @ApiModelProperty(value = "原始计划总应收金额")
    private Integer origSchdAmt;

    // 计划应还金额字段（单位：分）
    @ApiModelProperty(value = "当期应还本金金额")
    private Integer schdTotalPrin;

    @ApiModelProperty(value = "当期应还利息金额")
    private Integer schdTotalInt;

    @ApiModelProperty(value = "当期应还担保费金额")
    private Integer schdTotalGuarFee;

    @ApiModelProperty(value = "当期应还罚息金额")
    private Integer schdTotalPen;

    @ApiModelProperty(value = "当期应还提前结清手续费")
    private Integer schdTotalPreFee;

    @ApiModelProperty(value = "当期应还总金额")
    private Integer schdTotalAmt;

    // 优惠金额字段（单位：分）
    @ApiModelProperty(value = "优惠本金金额")
    private Integer coupPrin;

    @ApiModelProperty(value = "优惠利息金额")
    private Integer coupInt;

    @ApiModelProperty(value = "优惠担保费金额")
    private Integer coupGuarFee;

    @ApiModelProperty(value = "优惠总金额")
    private Integer coupAmt;

    // 调整金额字段（单位：分）
    @ApiModelProperty(value = "本金调整金额（可正负）")
    private Integer adjPrin;

    @ApiModelProperty(value = "利息调整金额（可正负）")
    private Integer adjInt;

    @ApiModelProperty(value = "担保费调整金额（可正负）")
    private Integer adjGuarFee;

    @ApiModelProperty(value = "罚息调整金额（可正负）")
    private Integer adjPen;

    @ApiModelProperty(value = "提前结清手续费调整金额（可正负）")
    private Integer adjPreFee;

    @ApiModelProperty(value = "总金额调整合计")
    private Integer adjAmt;

    // 已还金额字段（单位：分）
    @ApiModelProperty(value = "已还本金金额")
    private Integer paidPrin;

    @ApiModelProperty(value = "已还利息金额")
    private Integer paidInt;

    @ApiModelProperty(value = "已还担保费金额")
    private Integer paidGuaranteeFee;

    @ApiModelProperty(value = "已还罚息金额")
    private Integer paidPen;

    @ApiModelProperty(value = "已还提前结清手续费")
    private Integer paidPreFee;

    @ApiModelProperty(value = "已还总金额")
    private Integer paidAmt;

    // 未还金额字段（单位：分）
    @ApiModelProperty(value = "剩余未还本金金额")
    private Integer unpaidPrin;

    @ApiModelProperty(value = "剩余未还利息金额")
    private Integer unpaidInt;

    @ApiModelProperty(value = "剩余未还担保费金额")
    private Integer unpaidGuarFee;

    @ApiModelProperty(value = "剩余未还罚息金额")
    private Integer unpaidPen;

    @ApiModelProperty(value = "剩余未还提前结清手续费")
    private Integer unpaidPreFee;

    @ApiModelProperty(value = "剩余未还总金额")
    private Integer unpaidAmt;


    @ApiModelProperty(value = "实际结清时间")
    private Date paidOutTime;

    // 利息计算相关字段
    @ApiModelProperty(value = "本期计提利息金额")
    private Integer acctingInt;

    @ApiModelProperty(value = "本期计提罚息金额")
    private Integer acctingPen;

    // 退货相关字段
    @ApiModelProperty(value = "退货利息金额")
    private Integer refundInt;

    @ApiModelProperty(value = "退货本金金额")
    private Integer refundPrin;

    @ApiModelProperty(value = "当期退货担保费金额")
    private Integer refundGuarFee;

    @ApiModelProperty(value = "退货溢缴款金额")
    private Integer returnDepositBal;

    // 业务标识字段
    @ApiModelProperty(value = "扣款中标识（Y/N）")
    private String deductFlag;

    @ApiModelProperty(value = "是否已出账（Y/N）")
    private String outAccount;

    @ApiModelProperty(value = "是否第三方代偿（Y/N）")
    private String compensated;

    // 资金方信息
    @ApiModelProperty(value = "资金提供方编码")
    private String bank;

    @ApiModelProperty(value = "资产唯一编码")
    private String assetId;

    @ApiModelProperty(value = "出账日期")
    private Date outAccountAt;
}
