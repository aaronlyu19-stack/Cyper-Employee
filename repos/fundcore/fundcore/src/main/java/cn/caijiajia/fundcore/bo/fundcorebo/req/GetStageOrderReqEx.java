package cn.caijiajia.fundcore.bo.fundcorebo.req;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;

/**
 * 获取订单的增强类，只为增加IBankAware支持
 *
 * @Author wangjingyuan
 * @Date 2019-05-14 14:52
 * @Version 1.0
 **/
public class GetStageOrderReqEx extends GetStageOrderReq implements IBankAware {

    public GetStageOrderReqEx(GetStageOrderReq req) {
        super();
        setUid(req.getUid());
        setBank(req.getBank());
        setOrderNo(req.getOrderNo());
        setStatus(req.getStatus());
        setAssetId(req.getAssetId());
        setQueryBank(req.getQueryBank());
        setExtParam(req.getExtParam());
    }

}
