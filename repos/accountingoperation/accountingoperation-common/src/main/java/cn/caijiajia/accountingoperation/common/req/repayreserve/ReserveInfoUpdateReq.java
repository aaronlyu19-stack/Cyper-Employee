package cn.caijiajia.accountingoperation.common.req.repayreserve;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author xiayu
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveInfoUpdateReq {

    @ApiModelProperty("预约号")
    @NotBlank(message = "预约号不能为空")
    private String reserveNo;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("是否置为失败 默认false  true置为失败")
    private boolean setAsInvalid;
    @ApiModelProperty("是否检查操作人")
    private boolean checkCreator = true;
}
