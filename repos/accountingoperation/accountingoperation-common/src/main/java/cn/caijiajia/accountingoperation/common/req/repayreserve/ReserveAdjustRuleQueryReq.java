package cn.caijiajia.accountingoperation.common.req.repayreserve;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveAdjustRuleQueryReq {
  @ApiModelProperty(value = "调账组")
  private String adjustGroupName;

  @ApiModelProperty(value = "部门")
  private List<String> departmentCode;

  @ApiModelProperty(value = "状态")
  private String status;
}
