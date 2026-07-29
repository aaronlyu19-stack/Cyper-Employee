package cn.caijiajia.accountingoperation.common.req.repayreserve;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveReasonGroupGetReq {
  @ApiModelProperty(value = "状态,空查询所有")
  private String status;

  /**
   * 客户纬度场景，由贷后输出给前端透传
   */
  @ApiModelProperty("权限组类型：N-普通减免，Y-普通减免+特殊减免")
  private String type;

}
