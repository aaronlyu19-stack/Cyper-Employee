package cn.caijiajia.fundcore.service.fundcore.reexChange;

import cn.caijiajia.bankgateway.common.bo.OrderReexChangeBo;
import cn.caijiajia.bankgateway.common.bo.OrderReexChangeReq;

import java.util.List;

/**
 * Created by huangshimin on 2019-09-23.
 */
public interface IOrderReexChangeService {

    OrderReexChangeBo orderReexChangeApply(OrderReexChangeReq orderReexChangeReq);

    List<OrderReexChangeBo> orderReexChangeQuery(OrderReexChangeReq orderReexChangeReq);
}
