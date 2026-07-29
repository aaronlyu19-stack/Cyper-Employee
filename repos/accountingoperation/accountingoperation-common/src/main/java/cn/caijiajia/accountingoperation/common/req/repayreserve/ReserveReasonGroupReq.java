package cn.caijiajia.accountingoperation.common.req.repayreserve;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveReasonGroupReq {
  @ApiModelProperty(value = "调账组别", required = true)
  @NotBlank(message = "调账组别不能为空！")
  private String adjustGroupName;

  @ApiModelProperty(value = "调账原因组别", required = true)
  @NotNull(message = "调账原因不能为空！")
  @Size(min = 1, message = "调账原因不能为空！")
  private List<String> adjustReasonNames;

  @ApiModelProperty(value = "调增方向", required = true)
  @NotBlank(message = "调增方向不能为空！")
  private String adjustDirection;

}
