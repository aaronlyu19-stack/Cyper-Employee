package cn.caijiajia.accountingoperation.common.bo;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecreateOrderDetailBo {
	private String taskNo;

	private String assetId;

	private Integer totalOrderNos;

	private Integer totalAmount;

	private String submitTime;

	private String submitBy;

	private String auditTime;

	private String auditBy;

	private String taskStatus;

	private String recreateNo;
}
