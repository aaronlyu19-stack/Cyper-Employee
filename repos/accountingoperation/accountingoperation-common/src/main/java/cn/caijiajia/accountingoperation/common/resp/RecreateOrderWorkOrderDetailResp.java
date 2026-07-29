package cn.caijiajia.accountingoperation.common.resp;

import cn.caijiajia.accountingoperation.common.bo.RecreateOrderDetailBo;
import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RecreateOrderWorkOrderDetailResp {
	private List<RecreateOrderDetailBo> recreateOrderDetailList;
}
