package cn.caijiajia.lendengine.service.lendview;

import cn.caijiajia.lendengine.common.req.EquityOrderInfoReq;
import cn.caijiajia.lendengine.common.req.QueryOrderInfoReq;
import cn.caijiajia.lendengine.common.resp.OrderStatusCheckResp;
import cn.caijiajia.lendengine.common.resp.EquityOrderInfoResp;
import cn.caijiajia.lendengine.common.resp.QueryOrderInfoResp;

/**
 * @author handian
 * @Date 2021/12/6 11:37
 * @Description:
 */
public interface ILendViewService {

    /**
     * 订单信息查询(轻重，默认不查还享花)
     *
     * @param queryOrderInfoReq
     * @return
     */
    QueryOrderInfoResp queryOrderInfo(QueryOrderInfoReq queryOrderInfoReq);

    /**
     * 权益hold单订单信息查询
     *
     * @param equityOrderInfoReq 权益hold单订单查询参数
     * @return 权益hold单订单信息
     */
    EquityOrderInfoResp queryEquityOrderInfo(EquityOrderInfoReq equityOrderInfoReq);
    /**
     * 借款订单状态校验(包含借款、预借款)
     *
     * @param uid 用户uid
     * @return 借款订单校验结果
     */
    OrderStatusCheckResp closeOrderStatusCheck(String uid);
}
