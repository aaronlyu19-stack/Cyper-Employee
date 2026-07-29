package cn.caijiajia.accountingoperation.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RefundTrialConfigBo {
	/**
	 * 最大支持EXCEL行数
	 */
	private Integer refundTrialLimit = 1000;

	/**
	 * 每组容量
	 */
	private Integer partitionSize = 50;

}
