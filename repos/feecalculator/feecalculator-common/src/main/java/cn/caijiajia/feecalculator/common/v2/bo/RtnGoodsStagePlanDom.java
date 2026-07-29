package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 退货分期信息
 *
 * @Auther: houjun
 * @Date: 2020/5/10 10:54
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RtnGoodsStagePlanDom {

    @NotNull(message = "分期应还款日不能为空")
    @ApiModelProperty("分期应还款日")
    private Date repaymentDay;
    @ApiModelProperty("期数不能为空")
    @NotNull(message = "期数")
    private Integer stageNo;
    @NotNull(message = "应还金额成分不能为空")
    @Valid
    @ApiModelProperty("应还金额成分")
    private AmountComp amountComp;
    @NotNull(message = "已还金额成分不能为空")
    @Valid
    @ApiModelProperty("已还金额成分")
    private AmountComp paidAmountComp;
    @NotNull(message = "未还金额成分不能为空")
    @Valid
    @ApiModelProperty("未还金额成分不能为空")
    private AmountComp leftAmountComp;

    @NotNull(message = "已退货金额成分不能为空")
    @Valid
    @ApiModelProperty("已退货金额成分不能为空")
    private AmountComp returnedAmountComp;

    @ApiModelProperty("优惠减免金额成分")
    private AmountComp couponAmountComp;

    @ApiModelProperty("优惠应返现金额成分")
    private AmountComp rebateAmountComp;

    @ApiModelProperty("优惠已返现金额成分")
    private AmountComp rebatedAmountComp;

    @NotNull(message = "已退款溢缴金额不能为空")
    @ApiModelProperty("已退款溢缴金额,没有设为0")
    @Min(0)
    private Integer refundedAmount;


    /**************************以下字段废弃，请勿使用**************************/

    /**
     * 已退溢缴金额成分,主要是本金部分,内部逻辑使用
     */
    @Deprecated
    private AmountComp refundedAmountComp;

    @Deprecated
    private AmountComp repayAmountComp;


    public boolean isOverDue(Date applyRtnDay) {
        return applyRtnDay.after(repaymentDay);
    }

    /**
     * 申请退货日在应还款日前且已结清（提前还款场景的退货）
     *
     * @return
     */
    public boolean isPayOff() {
        return leftAmountComp.totalAmount() == 0 && amountComp.getPrincipal()>0;
    }

    /**
     * 分期是否已缩期
     * @return
     */
    public boolean isReducePlan(){
        return amountComp.totalAmount() == 0 && leftAmountComp.totalAmount() == 0 && paidAmountComp.totalAmount() == 0;
    }


    public boolean isRepaymentDayRefund(Date applyRtnDay) {
        return applyRtnDay.compareTo(repaymentDay) == 0;
    }

    public int canRefundAmount() {
        return paidAmountComp.getPrincipal() - refundedAmount;
    }

    public boolean canReturnFee(Date applyRtnDay) {
        if (isPayOff()) {
            return false;
        }
        return isRepaymentDayRefund(applyRtnDay) || applyRtnDay.before(repaymentDay);

    }

    public int canReduceRebateFee(){
        return IntegerUtil.subtract(rebatedAmountComp.getFee(), rebateAmountComp.getFee());
    }

    public int canReduceRebateWarrantyFee(){
        return IntegerUtil.subtract(rebatedAmountComp.getWarrantyFee(), rebateAmountComp.getWarrantyFee());
    }


}
