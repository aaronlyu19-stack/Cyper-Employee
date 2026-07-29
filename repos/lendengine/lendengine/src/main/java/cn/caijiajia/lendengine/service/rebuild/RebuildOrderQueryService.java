package cn.caijiajia.lendengine.service.rebuild;

import cn.caijiajia.lendengine.common.req.QueryRebuildOrderReq;
import cn.caijiajia.lendengine.common.resp.QueryRebuildOrderResp;

/**
 * @author handian
 * @Date 2021/11/16 18:00
 * @Description:
 */
public interface RebuildOrderQueryService {

    /**
     * 重建订单信息
     *
     * @param rebuildOrderReq
     * @return
     */
    QueryRebuildOrderResp rebuildOrderQuery(QueryRebuildOrderReq rebuildOrderReq);

}
