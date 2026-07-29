package cn.caijiajia.payment.service.refund.impl;

import cn.caijiajia.payment.common.req.RefundReq;
import cn.caijiajia.payment.common.resp.MerchPayResultResp;


/**
 * 退款服务
 * @author yude
 */
public interface IRefundService {

    /**
     * 退款
     * @param refundReq 退款请求
     * @return  退款结果
     */
    MerchPayResultResp refund(RefundReq refundReq);
}
