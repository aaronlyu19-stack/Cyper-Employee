package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 金额成分,单位为分,所有取值不允许为null，无值需传0
 *
 * @Auther: houjun
 * @Date: 2020/5/9 15:29
 * @Description:
 */
@Getter
@Setter
@AllArgsConstructor
@Builder
public class AmountComp {
    @NotNull
    @Min(0)
    @ApiModelProperty("本金")
    private Integer principal;
    @NotNull
    @Min(0)
    @ApiModelProperty("利息")
    @NotNull
    @Min(0)
    private Integer fee;
    @NotNull
    @Min(0)
    @ApiModelProperty("担保费")
    private Integer warrantyFee;
    @NotNull
    @Min(0)
    @ApiModelProperty("罚息")
    private Integer interest;
    @NotNull
    @Min(0)
    @ApiModelProperty("滞纳金")
    private Integer lateFee;
    @NotNull
    @Min(0)
    @ApiModelProperty("提前结清手续费")
    private Integer earlySettleFee;
    @NotNull
    @Min(0)
    @ApiModelProperty("复利")
    private Integer compoundInterest;

    public AmountComp() {
        this.principal = 0;
        this.fee = 0;
        this.warrantyFee = 0;
        this.interest = 0;
        this.lateFee = 0;
        this.earlySettleFee = 0;
        this.compoundInterest = 0;
    }

    public void addPrincipal(Integer value) {
        if (value == null) {
            return;
        }
        principal = principal + value;

    }

    public void addFee(Integer value) {
        if (value == null) {
            return;
        }
        fee = fee + value;

    }

    public void addWarrantyFee(Integer value) {
        if (value == null) {
            return;
        }
        warrantyFee = warrantyFee + value;

    }

    public int totalAmount() {
        return IntegerUtil.plusAll(principal, fee, warrantyFee, interest, lateFee, earlySettleFee, compoundInterest);
    }

}
