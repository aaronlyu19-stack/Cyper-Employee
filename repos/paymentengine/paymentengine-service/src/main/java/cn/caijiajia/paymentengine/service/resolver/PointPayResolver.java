package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.paymentengine.common.enums.PayResultCode;
import cn.caijiajia.paymentengine.domain.bo.pay.PayParams;
import cn.caijiajia.paymentengine.domain.bo.pay.PayResultBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeOutput;
import cn.caijiajia.paymentengine.feign.PointCoreFeignDelegate;
import cn.caijiajia.paymentengine.service.base.AbstractCommonPayResolver;
import cn.caijiajia.pointcore.constans.TransResultStatus;
import cn.caijiajia.pointcore.req.AddPendingPointTradeReq;
import cn.caijiajia.pointcore.resp.TransResultResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author wuxiaoxing
 * @create 2019-03-04 10:07
 */
@Service
public class PointPayResolver extends AbstractCommonPayResolver {

    @Autowired
    private PointCoreFeignDelegate pointTradeRpc;

    @Override
    public PayResultBo pay(PayParams payParams) {
        try {
            AddPendingPointTradeReq req = JSONObject.parseObject(payParams.getPayInfo(), AddPendingPointTradeReq.class);
            req.setBizSerial(payParams.getPayTradeNo());
            TransResultResp transResultResp = pointTradeRpc.tryAddPointTrade(req);
            if (TransResultStatus.SUCCESS.equals(transResultResp.getStatus())) {
                return pcFunctions.buildPayResultBo(transResultResp.getMessage(), null, payParams.getPayTradeNo(), JSON.parseObject(JSON.toJSONString(transResultResp)), PayResultCode.SUCCESS, null);
            } else {
                return pcFunctions.buildPayResultBo(transResultResp.getMessage(), null, payParams.getPayTradeNo(), null, PayResultCode.FAILURE, null);
            }
        } catch (Exception e) {
            return pcFunctions.buildPayResultBo(e.getMessage(), null, payParams.getPayTradeNo(), null, PayResultCode.FAILURE, null);
        }
    }

    @Override
    public PayTradeOutput dealPayResult(PayResultBo payResultBo) {
        if (PayResultCode.isNotFound(payResultBo.getPayResultCode())) {
            payResultBo.setPayResultCode(PayResultCode.PROCESSING);
        }
        if (PayResultCode.isSuccess(payResultBo.getPayResultCode())) {
            pointTradeRpc.confirmAddPointTrade(payResultBo.getPayTradeNo());
        } else if (PayResultCode.isFailure(payResultBo.getPayResultCode())) {
            pointTradeRpc.cancelAddPointTrade(payResultBo.getPayTradeNo());
        }

        safeAddPointBizSerialKey(payResultBo);

        return pcFunctions.updateStatusAndReturnOutput(payResultBo);
    }

    private void safeAddPointBizSerialKey(PayResultBo payResultBo) {
        JSONObject payDigest = payResultBo.getPayDigest();
        if (payDigest == null) {
            payDigest = new JSONObject();
        }
        payDigest.put("pointBizSerial", payResultBo.getPayTradeNo());
    }

    @Override
    public PayResultBo getPayResult(PayTradeBo payTradeBo) {
        return pcFunctions.getTryPayResult(payTradeBo);
    }
}
