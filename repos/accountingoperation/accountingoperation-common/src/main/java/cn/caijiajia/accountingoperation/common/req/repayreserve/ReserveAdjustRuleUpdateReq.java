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
public class ReserveAdjustRuleUpdateReq {
  @ApiModelProperty(value = "更新的规则No", required = true)
  @NotBlank(message = "ruleNo不能为空！")
  private String ruleNo;

  @NotBlank(message = "ruleName不能为空")
  @ApiModelProperty(value = "规则名称", required = true)
  private String ruleName;

  @ApiModelProperty("备注")
  private String remark;

  @ApiModelProperty("部门")
  private List<String> departmentCode;

  @ApiModelProperty("文件路径")
  private List<String> annexPaths;

  @ApiModelProperty(value = "逾期配置", required = true)
  @NotNull(message = "逾期配置不能为空！")
  @Size(min = 1, message = "逾期配置不能为空！")
  private List<ReserveAdjustRuleComponentReq> otherRules;

  @ApiModelProperty(value = "非逾期配置", required = true)
  @NotNull(message = "非逾期配置不能为空！")
  @Size(min = 1, message = "非逾期配置不能为空！")
  private List<ReserveAdjustRuleComponentReq> m0Rules;

}
