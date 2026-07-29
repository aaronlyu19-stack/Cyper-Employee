package cn.caijiajia.payment.service.paychannel.lianlianpay.client;

import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req.InstantPayConfirmReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req.InstantPayResultReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req.InstantPayToCorporateReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayConfirmResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayResultResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayToCorporateResp;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
public interface ILianLianPayClient {

    InstantPayToCorporateResp instantPayToCorporate(InstantPayToCorporateReq req);

    InstantPayResultResp instantPayResult(InstantPayResultReq req);
}
