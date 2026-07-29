package cn.caijiajia.accountingoperation.common.req.repayreserve;

import cn.caijiajia.guardplus.common.page.PageQueryReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReservePlanInfoQueryReq {

    @ApiModelProperty("预约号")
    @NotBlank(message = "预约号不能为空")
    private String reserveNo;
}
