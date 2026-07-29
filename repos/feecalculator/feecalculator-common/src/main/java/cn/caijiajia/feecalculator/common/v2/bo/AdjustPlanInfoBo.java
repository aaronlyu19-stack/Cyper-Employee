package cn.caijiajia.feecalculator.common.v2.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author zhangxin
 * @date 2019-09-04 17:53
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AdjustPlanInfoBo {

    @NotNull
    @ApiModelProperty("分期号")
    private String stagePlanNo;

    @NotNull
    @ApiModelProperty("还款日期")
    private Date repaymentDate;

    @NotNull
    @ApiModelProperty("剩余总金额")
    private Integer amount;

    @NotNull
    @ApiModelProperty("剩余本金")
    private Integer principal;

    @NotNull
    @ApiModelProperty("剩余手续费")
    private Integer fee;

    @ApiModelProperty("剩余罚息")
    private Integer interest;

    @ApiModelProperty("剩余滞纳金")
    private Integer lateFee;

    @ApiModelProperty("剩余保费")
    private Integer warrantyFee;
}
