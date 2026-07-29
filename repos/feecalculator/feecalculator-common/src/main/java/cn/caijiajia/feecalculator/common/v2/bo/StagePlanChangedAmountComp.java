package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Objects;

/**
 * 分期变化的金额成分明细
 *
 * @Auther: houjun
 * @Date: 2020/5/10 10:59
 * @Description:
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StagePlanChangedAmountComp {
    @NotNull
    @ApiModelProperty("分期编号")
    private Integer stageNo;

    @NotNull
    @ApiModelProperty("调整后应还款日")
    private Date adjustRepaymentDay;

    @ApiModelProperty("需要退款溢缴的金额")
    private Integer refundAmount;


    @ApiModelProperty("应还调整金额变化,正值为调增,负值为调减")
    @Valid
    private AmountComp adjustAmountComp;
    @ApiModelProperty("未还调整金额变化,正值为调增,负值为调减")
    @Valid
    private AmountComp adjustLeftAmountComp;

    @ApiModelProperty("退货金额变动成分,记账使用")
    @Valid
    private AmountComp rtnGoodsAmountComp;

    @ApiModelProperty("优惠减免金额变化，负值为调减")
    @Valid
    private AmountComp couponAdjAmountComp;

    @ApiModelProperty("优惠应返现金额变化，负值为调减")
    @Valid
    private AmountComp rebateAdjAmountComp;


    /**************************以下字段废弃，请勿使用**************************/

    @ApiModelProperty("需要退款溢缴的金额成分,已废弃，请勿使用")
    @Valid
    @Deprecated
    private AmountComp refundAmountComp;

    @ApiModelProperty("需要调减的金额成分,变化值，已废弃，请勿使用")
    @Valid
    @Deprecated
    private AmountComp adjustLessAmountComp;

    @ApiModelProperty("需要调增的金额成分,变化值，已废弃，请勿使用")
    @Valid
    @Deprecated
    private AmountComp adjustMoreAmountComp;


    public static StagePlanChangedAmountComp init(Integer stageNo) {
        Objects.requireNonNull(stageNo);
        StagePlanChangedAmountComp comp = new StagePlanChangedAmountComp();
        comp.setRefundAmount(0);
        comp.setAdjustAmountComp(new AmountComp());
        comp.setAdjustLeftAmountComp(new AmountComp());
        comp.setRtnGoodsAmountComp(new AmountComp());
        comp.setCouponAdjAmountComp(new AmountComp());
        comp.setRebateAdjAmountComp(new AmountComp());
        comp.setStageNo(stageNo);
        return comp;
    }


    public boolean isValid() {
        if (adjustAmountComp != null && adjustAmountComp.totalAmount() != 0) {
            return true;
        }
        if (adjustLeftAmountComp != null && adjustLeftAmountComp.totalAmount() != 0) {
            return true;
        }
        if (refundAmount != null && refundAmount != 0) {
            return true;
        }
        if (rtnGoodsAmountComp != null && rtnGoodsAmountComp.totalAmount() != 0) {
            return true;
        }

        return adjustRepaymentDay != null;
    }

    public void adjustLeftPrincipalForRtn(Integer principal) {
        if (principal == null) {
            return;
        }
        if (principal < 0) { //调减
            rtnGoodsAmountComp.addPrincipal(Math.abs(principal));
        }
        adjustLeftAmountComp.addPrincipal(principal);

    }

    public void adjustLeftFeeForRtn(Integer fee) {
        if (fee == null) {
            return;
        }
        if (fee < 0) { //调减
            rtnGoodsAmountComp.addFee(Math.abs(fee));
        }
        adjustLeftAmountComp.addFee(fee);
    }

    public void adjustLeftWarrantyFeeForRtn(Integer warrantyFee) {
        if (warrantyFee == null) {
            return;
        }
        if (warrantyFee < 0) { //调减
            rtnGoodsAmountComp.addWarrantyFee(Math.abs(warrantyFee));
        }
        adjustLeftAmountComp.addWarrantyFee(warrantyFee);
    }

    /**
     * 优惠券减免调减，应还、剩余调增
     * @param fee
     */
    public void adjustCouponFeeForRtn(Integer fee) {
        if (fee == null) {
            return;
        }
        couponAdjAmountComp.addFee(fee);
        adjustAmountComp.addFee(Math.abs(fee));
        adjustLeftAmountComp.addFee(Math.abs(fee));
    }

    public void adjustCouponWarrantyFeeForRtn(Integer warrantyFee) {
        if (warrantyFee == null) {
            return;
        }
        couponAdjAmountComp.addWarrantyFee(warrantyFee);
        adjustLeftAmountComp.addWarrantyFee(Math.abs(warrantyFee));
        adjustLeftAmountComp.addWarrantyFee(Math.abs(warrantyFee));
    }

    /**
     * 优惠券返现调减
     * @param fee
     */
    public void adjustRebateFeeForRtn(Integer fee) {
        if (fee == null) {
            return;
        }
        rebateAdjAmountComp.addFee(fee);
    }

    public void adjustRebateWarrantyFeeForRtn(Integer warrantyFee) {
        if (warrantyFee == null) {
            return;
        }
        rebateAdjAmountComp.addWarrantyFee(warrantyFee);
    }

    public void addRefundAmountForRtn(Integer value) {
        if (value == null) {
            return;
        }
        refundAmount = refundAmount + value;
        rtnGoodsAmountComp.addPrincipal(refundAmount);

    }
}
