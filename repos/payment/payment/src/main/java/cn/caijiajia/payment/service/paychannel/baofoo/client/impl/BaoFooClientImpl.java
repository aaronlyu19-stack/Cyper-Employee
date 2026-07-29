package cn.caijiajia.payment.service.paychannel.baofoo.client.impl;

import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
import cn.caijiajia.payment.service.paychannel.baofoo.client.IBaoFooClient;
import cn.caijiajia.payment.service.paychannel.baofoo.client.actualclient.IBaoFooPayHttpClient;
import cn.caijiajia.payment.service.paychannel.baofoo.client.actualclient.impl.BaoFooPayGwClientImpl;
import cn.caijiajia.payment.service.paychannel.baofoo.client.delegator.BaoFooUserPayInnerDelegator;
import cn.caijiajia.payment.service.paychannel.baofoo.client.delegator.constants.TxnSubTypeEnum;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.req.BaoFooUserPayShareResultInnerReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp.BaoFooCardVerifyInnerResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp.BaoFooUserPayShareResultInnerResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooCardVerifyReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooUserPayShareResultReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooCardVerifyResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooUserPayShareResultResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.userpay.BaoFooUserPayReqBuilder;
import cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.userpay.BaoFooUserPayRespBuilder;
import cn.caijiajia.payment.service.paychannel.baofoo.service.config.BaoFooConfigAdapter;
import cn.caijiajia.payment.service.paychannel.baofoo.service.config.BaoFooConfigGather;
import cn.caijiajia.payment.util.PayPropertyValidator;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.userpay.BaoFooCardVerifyReqBuilder.buildDataContent;
import static cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.userpay.BaoFooCardVerifyReqBuilder.buildReqMap;
import static cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.userpay.BaoFooCardVerifyRespBuilder.buildBaoFooCardVerifyResp;

/**
 * @author liMingLiang
 * @date 2019/10/12
 */
@Slf4j
@Component
public class BaoFooClientImpl implements IBaoFooClient {

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private BaoFooConfigGather configGather;

    @Resource(type = BaoFooPayGwClientImpl.class)
    private IBaoFooPayHttpClient baoFooPayHttpClient;

    @Autowired
    private BaoFooUserPayInnerDelegator baoFooUserPayInnerDelegator;

    @Autowired
    private BaoFooConfigAdapter baoFooConfigAdapter;

    @Override
    public BaoFooCardVerifyResp cardVerify(BaoFooCardVerifyReq req) {
        validator.validate(req);
        BaoFooPayProperty property = configGather.baoFooCardVerify();
        String dataContent = buildDataContent(property, req);
        String respStr = baoFooPayHttpClient.doPostFormValidationCard(buildReqMap(property, dataContent));
        BaoFooCardVerifyInnerResp innerResp = JSON.parseObject(respStr, BaoFooCardVerifyInnerResp.class);
        return buildBaoFooCardVerifyResp(innerResp);
    }

    @Override
    public BaoFooUserPayShareResultResp userPayShareResult(BaoFooUserPayShareResultReq req) {
        validator.validate(req);
        BaoFooPayProperty property = baoFooConfigAdapter.baoFooPayConfigOfMerchantId(req.getMerchantId());
        BaoFooUserPayShareResultInnerReq innerReq = BaoFooUserPayReqBuilder.buildRepayShareResultReq(req, property);
        TxnSubTypeEnum txnSubTypeEnum = TxnSubTypeEnum.QUERY_SHARE;
        innerReq.setTxnSubType(txnSubTypeEnum.getValue());
        String respStr = baoFooUserPayInnerDelegator.callBaoFoo(innerReq, property, txnSubTypeEnum);
        BaoFooUserPayShareResultInnerResp innerResp = JSON.parseObject(respStr, BaoFooUserPayShareResultInnerResp.class);
        return BaoFooUserPayRespBuilder.buildRepayShareResultResp(innerResp, req.getLaunchTime());
    }

}
