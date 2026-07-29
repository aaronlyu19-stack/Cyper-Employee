package cn.caijiajia.lendengine.common.bo;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class StageBoV2 {
	private Integer stage;
	private Integer min;
	private Integer max;
	private boolean defaultStage=false;
	private boolean enable = false;
	/**
	 * 角标
	 */
	private String cornerMark;
	/**
	 * 推荐语
	 */
	private String recommendRemark;
}
