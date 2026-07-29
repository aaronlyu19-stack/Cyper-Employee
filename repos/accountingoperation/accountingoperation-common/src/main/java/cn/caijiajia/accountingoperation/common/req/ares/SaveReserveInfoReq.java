package cn.caijiajia.accountingoperation.common.req.ares;

import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 保存预约信息
 *
 * @author: wuqingwu
 * @create: 2025/09/19 14:59
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaveReserveInfoReq {
    @ApiModelProperty(value = "uid")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty(value = "应还金额")
    @Min(value = 1,message = "应还金额不能为空且大于0")
    private int amount;

    @ApiModelProperty(value = "实还金额")
    @Min(value = 1,message = "实还金额不能为空且大于0")
    private int repayAmount;

    @ApiModelProperty(value = "还款分期")
    @NotNull(message = "还款的分期不能为null")
    private List<ReservePlanInfoDto> planInfos;

    @ApiModelProperty(value = "是否部分还款：Y-是，N-否")
    @NotBlank(message = "是否部分还款不能为空")
    private String partRepayFlag;


    @ApiModelProperty(value = "内部操作员")
    @NotBlank(message = "内部操作员不能为空")
    private String operator;

    @ApiModelProperty(value = "外部操作员")
    @NotBlank(message = "外部操作员不能为空")
    private String extraOperator;
}
