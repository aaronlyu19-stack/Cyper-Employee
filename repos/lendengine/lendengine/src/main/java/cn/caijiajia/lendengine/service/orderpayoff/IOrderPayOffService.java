package cn.caijiajia.lendengine.service.orderpayoff;

import cn.caijiajia.lendengine.domain.TOrderPayoff;

import java.util.List;


/**
 * @auther: handian
 * @createTime: 2022年07月11日11:32 上午
 * @Description:
 */
public interface IOrderPayOffService {

    OrderPayOff getByOrderNo(String orderNo, String applyStatus);

    List<OrderPayOff> getByOrderNos(List<String> orderNo, String applyStatus);

    int saveNoError(OrderPayOff orderPayOff);

    int batchSave(List<TOrderPayoff> orderPayOffs);

}
