package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.bo.RecreateOrderApproveDetailBo;
import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RecreateOrderApproveDetailResp {
	private List<RecreateOrderApproveDetailBo> recreateOrderApproveDetailBos;

	private Integer totalCount;

	private Integer totalAmount;

}
