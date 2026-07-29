package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.common.req.SignPaymentSendReq;
import cn.caijiajia.hbloandeal.common.req.SignPaymentVerifyReq;
import cn.caijiajia.hbloandeal.common.resp.PreSignPaymentResp;
import cn.caijiajia.hbloandeal.common.resp.SignPaymentSendResp;
import cn.caijiajia.hbloandeal.common.resp.SignPaymentVerifyResp;

/**
 * @Auther: zhaoyakun
 * @Date: 2019-05-17
 * @Description: 协议支付前置服务
 */
public interface SignPaymentService {

    /**
     * 获取协议支付前置主页
     *
     * @return
     */
    PreSignPaymentResp preSign(String cardId, String scene,String assetBank,String assetProductId,String reSignScene,String accountType);

    /**
     * 动码发送
     *
     * @param req
     * @return
     */
    SignPaymentSendResp send(SignPaymentSendReq req);

    /**
     * 动码验证
     *
     * @param req
     * @return
     */
    SignPaymentVerifyResp verify(SignPaymentVerifyReq req);
}
