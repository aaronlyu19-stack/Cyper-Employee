package cn.caijiajia.lendfacade.common.bo;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RepayTypeBo {
	private String repayTypCode;
	private String repayTypName;
	private String productCd;
	private boolean defaultRepay = false;
	private boolean enable = true;
	/**
	 * 角标
	 */
	private String cornerMark;
	/**
	 * 备注
	 */
	private String remark;

	private Integer priority;

	private List<StageBo> stageBoList;
}
