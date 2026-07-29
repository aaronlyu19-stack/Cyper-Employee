package cn.caijiajia.payment.service.paychannel.lianlianpay.client.impl;

import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.manage.LianLianPayProperty;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.ILianLianPayClient;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.actualclient.ILianLianPayActualClient;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.PostMsg;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req.InstantPayConfirmInnerReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req.InstantPayResultInnerReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req.InstantPaySubmitInnerReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req.InstantPayConfirmReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req.InstantPayResultReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.req.InstantPayToCorporateReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayConfirmResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayResultResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayToCorporateResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.service.LlPayConfigProvider;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.util.LlPayChecker;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.util.ReqBuilder;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.util.RespBuilder;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.PayPropertyValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
@Slf4j
@Component
public class LianLianPayClientImpl implements ILianLianPayClient {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private LlPayConfigProvider llPayConfigProvider;

    @Autowired
    private ReqBuilder reqBuilder;

    @Autowired
    private LlPayChecker llPayChecker;

    @Autowired
    private ILianLianPayActualClient lianLianPayActualClient;

    @Override
    public InstantPayToCorporateResp instantPayToCorporate(InstantPayToCorporateReq req) {
        validator.validate(req);
        LianLianPayProperty property = llPayConfigProvider.safetyObtain(req.getMerchantId());
        InstantPaySubmitInnerReq innerReq = reqBuilder.buildForInstantPayToCorporate(req);
        llPayChecker.instantPayToCorporate(innerReq);
        PAY_LOG.info(LogPayLoad.of("「连连支付付款申请」解密请求", innerReq));
        PostMsg postMsg = reqBuilder.buildPostMsg(property, innerReq, innerReq::setSign);
        String respStr = lianLianPayActualClient.instantPay(postMsg);
        return RespBuilder.buildInstantPayToCorporateResp(respStr, property.getPublicKey());
    }

    @Override
    public InstantPayResultResp instantPayResult(InstantPayResultReq req) {
        validator.validate(req);
        LianLianPayProperty property = llPayConfigProvider.safetyObtain(req.getMerchantId());
        InstantPayResultInnerReq innerReq = reqBuilder.buildForInstantPayResult(req);
        llPayChecker.instantPayResult(innerReq);
        String sign = reqBuilder.calcSign(innerReq, property.getPrivateKey());
        innerReq.setSign(sign);
        String respStr = lianLianPayActualClient.instantPayResult(innerReq);
        return RespBuilder.buildInstantPayResultResp(respStr, property.getPublicKey());
    }

}
