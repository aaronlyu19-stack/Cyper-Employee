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
public class ReserveAdjustRuleReq {
  @ApiModelProperty(value = "调账组", required = true)
  @NotBlank(message = "组别不能为空！")
  private String adjustGroupName;

  @ApiModelProperty(value = "规则名称", required = true)
  @NotBlank(message = "规则名称不能为空")
  private String ruleName;

  @ApiModelProperty("备注")
  private String remark;

  @ApiModelProperty(value = "客户最小逾期天数", required = true)
  @NotNull(message = "客户最小逾期天数不能为空！")
  @Range(min = 0, max = 9999, message = "逾期天数0到9999之间")
  private Integer overdueBeginDay;

  @ApiModelProperty(value = "客户最大逾期天数", required = true)
  @NotNull(message = "客户最大逾期天数不能为空！")
  @Range(min = 0, max = 9999, message = "逾期天数0到9999之间")
  private Integer overdueEndDay;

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
