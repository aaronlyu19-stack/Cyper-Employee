package cn.caijiajia.accountingoperation.common.req.reserve;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.Valid;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author maxinyu
 * @description:
 * @date 2023-10-12 18:43
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineReserveDetailReq implements Serializable {
    private static final long serialVersionUID = 6648309874374948246L;

    @ApiModelProperty("预约号")
    @Length(max = 45, message = "预约号长度不支持")
    @NotBlank(message = "预约号不能为空")
    protected String reserveNo;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("还款金额")
    @NotNull(message = "预约还款金额不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "预约还款金额（实际）必须大于0")
    protected Integer repayAmount;

    @ApiModelProperty("预约分期明细")
    @NotNull(message = "预约分期明细不能为空")
    @Valid
    protected List<ReserveDetail> reserveDetails;

    @ApiModel("预约分期明细")
    @Data
    public static class ReserveDetail {
        @ApiModelProperty("分期号")
        @NotBlank(message = "预约分期号不能为空")
        protected String stagePlanNo;

        @ApiModelProperty("还款金额")
        @NotNull(message = "预约还款金额不能为空")
        @DecimalMin(value = "0", message = "预约还款金额（实际）必须大于等于0")
        protected Integer repayAmount;

    }
}
