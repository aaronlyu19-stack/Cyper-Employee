package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@ApiModel(value = "还款方式")
public class RepayTypeBoV3 {
	@ApiModelProperty(value = "还款方式编码")
	private String repayTypCode;
	@ApiModelProperty(value = "还款方式名称")
	private String repayTypName;
	@ApiModelProperty(value = "产品编码，同产品工厂编码")
	private String productCd;
	@ApiModelProperty(value = "是否默认")
	private boolean defaultRepay = false;
	@ApiModelProperty(value = "是否启用")
	private boolean enable = true;
	/**
	 * 角标
	 */
	@ApiModelProperty(value = "角标")
	private String cornerMark;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "优先级")
	private Integer priority;

	@ApiModelProperty(value = "分期信息")
	private List<StageBoV3> stageBoV3List;
}
