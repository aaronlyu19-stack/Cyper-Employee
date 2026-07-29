package cn.caijiajia.accountingoperation.common.req.repayreserve;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveReasonReq {
  @ApiModelProperty(value = "原因", required = true)
  @NotBlank(message = "原因不能为空！")
  private String adjustReasonName;

  @ApiModelProperty(value = "状态")
  private String status;

}
