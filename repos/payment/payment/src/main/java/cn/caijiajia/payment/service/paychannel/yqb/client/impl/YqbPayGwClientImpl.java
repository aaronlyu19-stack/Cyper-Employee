package cn.caijiajia.payment.service.paychannel.yqb.client.impl;

import cn.caijiajia.payment.service.common.paygw.IPayGwClient;
import cn.caijiajia.payment.service.paychannel.yqb.client.IYqbHttpClient;
import cn.caijiajia.payment.service.paychannel.yqb.client.impl.paygw.YqbIapsBuilder;
import cn.caijiajia.payment.service.paychannel.yqb.impl.YqbFunctions;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req.CapsReq;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.resp.CapsResp;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req.IapsSignReq;
import cn.caijiajia.payment.service.paychannel.yqb.service.iaps.bo.req.IapsSmsReq;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/23
 */
@Component
public class YqbPayGwClientImpl implements IYqbHttpClient {

    @Autowired
    private IPayGwClient payGwClient;

    @Autowired
    private YqbFunctions yqbFunctions;

    @Override
    public CapsResp accountSignUp(CapsReq req) {
        String respStr = payGwClient.doPostPingAnYqbJson(JSON.toJSONString(req));
        return JSON.parseObject(respStr, CapsResp.class);
    }

    @Override
    public CapsResp bankCardInfoByAccount(CapsReq req) {
        String respStr = payGwClient.doPostPingAnYqbJson(JSON.toJSONString(req));
        return JSON.parseObject(respStr, CapsResp.class);
    }

    @Override
    public String preSignCard(IapsSignReq req) {
        Map<String, String> formMap = YqbIapsBuilder.buildFormForIaps(req);
        String rawResp = payGwClient.doPostPingAnYqbForm(formMap);
        return YqbIapsBuilder.buildResp(rawResp, yqbFunctions.getYqbConfig());
    }

    @Override
    public String resumeSignCard(IapsSmsReq req) {
        Map<String, String> formMap = YqbIapsBuilder.buildFormForIaps(req);
        String rawResp = payGwClient.doPostPingAnYqbForm(formMap);
        return YqbIapsBuilder.buildResp(rawResp, yqbFunctions.getYqbConfig());
    }

    @Override
    public CapsResp repaySubmit(CapsReq req) {
        String respStr = payGwClient.doPostPingAnYqbJson(JSON.toJSONString(req));
        return JSON.parseObject(respStr, CapsResp.class);
    }

    @Override
    public CapsResp repayResult(CapsReq req) {
        String respStr = payGwClient.doPostPingAnYqbJson(JSON.toJSONString(req));
        return JSON.parseObject(respStr, CapsResp.class);
    }

    @Override
    public CapsResp systemRepayBalance(CapsReq req) {
        String respStr = payGwClient.doPostPingAnYqbJson(JSON.toJSONString(req));
        return JSON.parseObject(respStr, CapsResp.class);
    }

    @Override
    public CapsResp systemMerchantAmount(CapsReq req) {
        String respStr = payGwClient.doPostPingAnYqbJson(JSON.toJSONString(req));
        return JSON.parseObject(respStr, CapsResp.class);
    }
}
