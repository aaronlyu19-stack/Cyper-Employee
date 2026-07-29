package cn.caijiajia.accountingoperation.common.req.ares;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 更新预约信息
 *
 * @author: wuqingwu
 * @create: 2025/09/19 16:22
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AresUpdateReserveInfoReq {

    @ApiModelProperty("预约号")
    @NotBlank(message = "预约号不能为空")
    private String reserveNo;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("是否置为失败 默认false  true置为失败")
    private boolean setAsInvalid;
    @ApiModelProperty(value = "内部操作员")
    @NotBlank(message = "内部操作员不能为空")
    private String operator;
    @ApiModelProperty(value = "外部操作员")
    @NotBlank(message = "外部操作员不能为空")
    private String extraOperator;
}
