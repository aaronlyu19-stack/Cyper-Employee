package cn.caijiajia.fundcore.service.fundcore.ultra;

import cn.caijiajia.bankgateway.common.req.UltraOrderRebuildReq;
import cn.caijiajia.bankgateway.common.req.UltraOrderResetStatusReq;
import cn.caijiajia.bankgateway.common.resp.UltraOrderRebuildResp;
import cn.caijiajia.bankgateway.common.resp.UltraOrderResetStatusResp;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundcore.domain.StageOrder;

/**
 * 超放订单修复接口
 *
 * @Author wangjingyuan
 * @Date 2020-03-06 15:53
 * @Version 1.0
 **/
public interface IUltraOrderFixService {

    /**
     * 修复订单状态
     *
     * @param req
     * @return
     */
    UltraOrderResetStatusResp resetStatus(UltraOrderResetStatusReq req, FundsPartner fundsPartner, StageOrder order);

    /**
     * 重建订单
     *
     * @param req
     * @return
     */
    UltraOrderRebuildResp rebuildOrder(UltraOrderRebuildReq req);
}
