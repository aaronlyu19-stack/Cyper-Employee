package cn.caijiajia.accountingoperation.common.req.repayreserve;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveAdjustRuleStatusUpdateReq {
  @ApiModelProperty(value = "更新的规则No", required = true)
  @NotBlank(message = "ruleNo不能为空！")
  private String ruleNo;

  @ApiModelProperty(value = "状态", required = true)
  @NotNull(message = "状态不能为空！")
  private String  status;

}
