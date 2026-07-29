package cn.caijiajia.accountingoperation.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecreateOrderWorkOrderDetailReq {
	@ApiModelProperty("任务号")
	private String taskNo;

	@ApiModelProperty("原资方订单号")
	private String orderNo;

	@NotBlank
	@ApiModelProperty("资金包")
	private String assetId;

	@ApiModelProperty("任务状态")
	private String taskStatus;

	@ApiModelProperty("经办日期")
	private String submitTime;

	@ApiModelProperty("审核日期")
	private String auditTime;
}
