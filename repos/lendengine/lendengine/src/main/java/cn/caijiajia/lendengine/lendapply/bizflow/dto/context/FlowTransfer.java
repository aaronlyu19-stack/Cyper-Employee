package cn.caijiajia.lendengine.lendapply.bizflow.dto.context;

import cn.caijiajia.lendengine.service.loan.NewConfirmOrderReq;
import cn.caijiajia.lendengine.service.loan.OrderInfoLCBo;
import lombok.Getter;
import lombok.Setter;

/**
 * @author limingliang
 */
@Getter
@Setter
public class FlowTransfer {

    private OrderInfoLCBo orderInfoLcBo;

    private NewConfirmOrderReq newCreateOrderReq;
}
