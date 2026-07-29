package cn.caijiajia.accountingoperation.common.bo;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class RecreateOrderApproveDetailBo {

	private String dockingOrderNo;

	private String bank;

	private String assetId;

	private String customerName;

	private String uid;

	private Integer principle;

	private String loanStatus;

	private String dockingStatus;

	private String routeLendStatus;

	private String routeLendBank;
}
