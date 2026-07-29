package cn.caijiajia.accountingoperation.common.req.repayreserve;


import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveAdjustRuleComponentReq {
  @ApiModelProperty(value = "成分", required = true)
  @NotNull(message = "成分不能为空！")
  private ComponentsEnum component;

  @ApiModelProperty(value = "上限", required = true)
  @NotBlank(message = "上限不能为空！")
  @Min(value = 0, message = "上限最小值0")
  private Integer percent;

}
