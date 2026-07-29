package cn.caijiajia.accountingoperation.common.req;


import cn.caijiajia.accountingoperation.common.bo.AccountAdjustReserveOrderInfoBo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountAdjustReserveCommitReq {

    @NotBlank(message = "调整方向不能为空！")
    @ApiModelProperty(value = "调整方向 UP,DOWN", required = true)
    private String adjustDirection;

    /**
     * 调账维度： TRANSVERSE:横向|LONGITUDINAL:纵向
     */
    @NotBlank(message = "调账维度不能为空！")
    @ApiModelProperty(value = "调账维度：TRANSVERSE:横向|LONGITUDINAL:纵向", required = true)
    private String adjustDimension;

    @NotBlank(message = "调整类型不能为空！")
    @ApiModelProperty(value = "调整类型", required = true)
    private String adjustType;

    @NotBlank(message = "调账原因不能为空！")
    @ApiModelProperty(value = "调账原因", required = true)
    private String adjustReason;

    @ApiModelProperty(value = "调整的订单信息", required = true)
    @NotEmpty(message = "调整的订单不能为空！！")
    private List<AccountAdjustReserveOrderInfoBo> orderInfos;

    @ApiModelProperty("附件上传文件路径")
    private List<String> annexPaths;

}
