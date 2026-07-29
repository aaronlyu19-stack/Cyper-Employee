package cn.caijiajia.payment.service.paychannel.yqb.client.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.service.paychannel.yqb.client.IYqbHttpClient;
import cn.caijiajia.payment.service.paychannel.yqb.client.impl.retrofit.caps.YqbCapsService;
import cn.caijiajia.payment.service.paychannel.yqb.client.impl.retrofit.iaps.YqbIapsService;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req.CapsReq;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.resp.CapsResp;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req.IapsSignReq;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req.IapsSmsReq;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;

/**
 * @author liMingLiang
 * @date 2019/9/23
 */
@Slf4j
public class YqbRetrofitClientImpl implements IYqbHttpClient {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private YqbIapsService yqbIapsService;

    @Autowired
    private YqbCapsService yqbCapsService;

    @Override
    public CapsResp accountSignUp(CapsReq req) {
        Call<CapsResp> c = yqbCapsService.creditCard(req);
        Response<CapsResp> cResponse;
        try {
            cResponse = c.execute();
        } catch (IOException e) {
            PAY_LOG.error(e, "平安壹钱包信用卡还款「账户注册」网络异常");
            throw new CjjServerException(e);
        }
        return cResponse.body();
    }

    @Override
    public CapsResp bankCardInfoByAccount(CapsReq req) {
        Call<CapsResp> c = yqbCapsService.creditCard(req);
        Response<CapsResp> cResponse;
        try {
            cResponse = c.execute();
        } catch (IOException e) {
            PAY_LOG.error(e, "平安壹钱包信用卡还款「绑卡信息查询」网络异常");
            throw new CjjServerException(e);
        }
        return cResponse.body();
    }

    @Override
    public String preSignCard(IapsSignReq req) {
        Call<String> c = yqbIapsService.signCard(req);
        Response<String> cResponse;
        try {
            cResponse = c.execute();
        } catch (IOException e) {
            PAY_LOG.error(e, "平安壹钱包协议支付签约「预绑卡」网络异常");
            throw new CjjServerException(e);
        }
        return cResponse.body();
    }

    @Override
    public String resumeSignCard(IapsSmsReq req) {
        Call<String> c = yqbIapsService.signCard(req);
        Response<String> cResponse;
        try {
            cResponse = c.execute();
        } catch (IOException e) {
            PAY_LOG.error(e, "平安壹钱包协议支付签约「验动码」网络异常");
            throw new CjjServerException(e);
        }
        return cResponse.body();
    }

    @Override
    public CapsResp repaySubmit(CapsReq req) {
        Call<CapsResp> c = yqbCapsService.creditCard(req);
        Response<CapsResp> cResponse;
        try {
            cResponse = c.execute();
        } catch (IOException e) {
            PAY_LOG.error(e, "平安壹钱包CAPS「还款提交」网络异常");
            throw new CjjServerException(e);
        }
        return cResponse.body();
    }

    @Override
    public CapsResp repayResult(CapsReq req) {
        Call<CapsResp> c = yqbCapsService.creditCard(req);
        Response<CapsResp> cResponse;
        try {
            cResponse = c.execute();
        } catch (IOException e) {
            PAY_LOG.error(e, "平安壹钱包CAPS「还款结果查询」网络异常");
            throw new CjjServerException(e);
        }
        return cResponse.body();
    }

    @Override
    public CapsResp systemRepayBalance(CapsReq req) {
        Call<CapsResp> c = yqbCapsService.creditCard(req);
        Response<CapsResp> cResponse;
        try {
            cResponse = c.execute();
        } catch (IOException e) {
            PAY_LOG.error(e, "平安壹钱包CAPS「系统垫资余额」网络异常");
            throw new CjjServerException(e);
        }
        return cResponse.body();
    }

    @Override
    public CapsResp systemMerchantAmount(CapsReq req) {
        Call<CapsResp> c = yqbCapsService.creditCard(req);
        Response<CapsResp> cResponse;
        try {
            cResponse = c.execute();
        } catch (IOException e) {
            PAY_LOG.error(e, "平安壹钱包CAPS「商户余额查询」网络异常");
            throw new CjjServerException(e);
        }
        return cResponse.body();
    }
}
