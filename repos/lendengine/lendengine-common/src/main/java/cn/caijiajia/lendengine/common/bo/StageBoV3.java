package cn.caijiajia.lendengine.common.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@ApiModel(value = "分期信息")
public class StageBoV3 {
	@ApiModelProperty(value = "期次")
	private Integer stage;
	@ApiModelProperty(value = "最小金额")
	private Integer min;
	@ApiModelProperty(value = "最大金额")
	private Integer max;
	@ApiModelProperty(value = "默认分期")
	private boolean defaultStage=false;
	@ApiModelProperty(value = "是否启用")
	private boolean enable = false;
	/**
	 * 角标
	 */
	@ApiModelProperty(value = "角标")
	private String cornerMark;
	/**
	 * 推荐语
	 */
	@ApiModelProperty(value = "推荐语")
	private String recommendRemark;
	/**
	 * 优先级
	 */
	private Integer priority;
}
