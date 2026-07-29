package cn.caijiajia.lendfacade.common.bo;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class StageBo {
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
