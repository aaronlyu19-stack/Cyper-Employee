package cn.caijiajia.accountingoperation.common.req.repayreserve;


import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveInfoSaveReq {

    @ApiModelProperty(value = "uid")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty(value = "应还金额")
    @Min(1)
    private int amount;

    @ApiModelProperty(value = "实际还金额")
    @Min(1)
    private int repayAmount;

    @ApiModelProperty(value = "还款分期")
    @NotNull(message = "还款的分期不能为null")
    List<ReservePlanInfoDto> planInfos;

    @ApiModelProperty(value = "是否部分还款：Y-是，N-否")
    private String parRepaymentFlag;

    @ApiModelProperty(value = "预约来源")
    private String reserveChannel;
}
