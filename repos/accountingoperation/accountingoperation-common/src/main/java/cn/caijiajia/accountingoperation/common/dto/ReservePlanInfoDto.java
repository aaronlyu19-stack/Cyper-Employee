package cn.caijiajia.accountingoperation.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReservePlanInfoDto {

    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不能为空")
    private String orderNo;
    @ApiModelProperty("分期号")
    @NotBlank(message = "分期号不能为空")
    private String planNo;
    @ApiModelProperty("期数")
    @NotNull(message = "期数不能为空")
    private Integer stageNo;
    @ApiModelProperty("还款日期")
    @NotNull(message = "还款日期不能为空")
    private Date repayDate;
    @ApiModelProperty("应还金额")
    @Min(value = 1,message = "应还金额不能为空且大于0")
    private int amount;
    @ApiModelProperty("实还金额")
    @Min(value = 1,message = "实还金额不能为空且大于0")
    private int repayAmount;

    /**
     * 账单号
     */
    private String stmtNo;

    /**
     * 逾期天数
     */
    private Integer overdueDays;
}
