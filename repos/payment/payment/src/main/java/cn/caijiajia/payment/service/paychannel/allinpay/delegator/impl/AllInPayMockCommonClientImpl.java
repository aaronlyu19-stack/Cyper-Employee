package cn.caijiajia.payment.service.paychannel.allinpay.delegator.impl;

import cn.caijiajia.allinpay.bo.AllinpayRequestBo;
import cn.caijiajia.payment.service.paychannel.allinpay.AllinPayTransService;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.IAllInPayCommonClient;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.AccountInfoQueryReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.TransResultQueryReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.AccountInfoQueryResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.TransResultQueryResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayBaseResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayWithBizCodeBaseResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.util.AllInPayCommonRequestBuilder;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
@Slf4j
public class AllInPayMockCommonClientImpl implements IAllInPayCommonClient {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private AllinPayTransService allinPayTransService;

    @Autowired
    private ModelMapper modelMapper;

    private <T extends AllInPayWithBizCodeBaseResp> T assembleResp(Class<T> clz) {
        AllInPayWithBizCodeBaseResp resp = new AllInPayWithBizCodeBaseResp();
        resp.setRespStatus(AllInPayBaseResp.Status.SUCCESS);
        resp.setRespCode("0000");
        resp.setRespMsg("respMock成功");
        resp.setBizRespCode("0000");
        resp.setBizRespMsg("bizMock成功");
        return modelMapper.map(resp, clz);
    }

    private <T extends AllInPayBaseResp> T assembleRespBase(Class<T> clz) {
        AllInPayBaseResp resp = new AllInPayBaseResp();
        resp.setRespStatus(AllInPayBaseResp.Status.SUCCESS);
        resp.setRespCode("0000");
        resp.setRespMsg("respMock成功");
        return modelMapper.map(resp, clz);
    }

    @Override
    public TransResultQueryResp transResultQuery(TransResultQueryReq req) {
        AllinpayRequestBo allinpayRequestBo = allinPayTransService.allInPayConfigByMerchantId(req.getBizType(), req.getMerchantId());
        AllInPayCommonRequestBuilder.assembleTransResultQuery(req, allinpayRequestBo);
        PAY_LOG.error(null, "通联支付解密请求「MOCK 交易查询200004」" + JSON.toJSONString(allinpayRequestBo));
        TransResultQueryResp resp = assembleResp(TransResultQueryResp.class);
        resp.setAmount(100L);
        return resp;
    }

    @Override
    public AccountInfoQueryResp accountInfoQuery(AccountInfoQueryReq req) {
        AllinpayRequestBo allinpayRequestBo = allinPayTransService.allInPayConfigByMerchantId(req.getBizType(), req.getMerchantId());
        AllInPayCommonRequestBuilder.assembleAccountInfoQuery(req, allinpayRequestBo);
        PAY_LOG.error(null, "通联支付解密请求「MOCK 账户信息查询300000」" + JSON.toJSONString(allinpayRequestBo));
        AccountInfoQueryResp resp = assembleRespBase(AccountInfoQueryResp.class);
        resp.setCanWithDraw(true);
        resp.setAmount(9000L);
        return resp;
    }

}
