package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.payment.common.req.PaymentCipherReq;
import cn.caijiajia.payment.common.req.UserPayReq;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.paymentengine.common.enums.PayResultCode;
import cn.caijiajia.paymentengine.domain.bo.pay.PayParams;
import cn.caijiajia.paymentengine.domain.bo.pay.PayResultBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTradeBo;
import cn.caijiajia.paymentengine.feign.PaymentFeignDelegate;
import cn.caijiajia.paymentengine.service.base.AbstractCommonPayResolver;
import cn.caijiajia.paymentengine.service.pay.IPayResolver;
import cn.caijiajia.paymentengine.util.CryptoUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * <p>用户支付（银行卡扣款）业务，用于支持上游系统 (tradeorder)
 * 发起用户的卡扣款操作。当前系统并不 处理真正的扣款逻辑，而是调用
 * (payment) 处理。</p>
 *
 * <ol>
 * <li>
 * paymentcore 文档参考：
 * <a href="http://gitlab.caijj.net/yanfayibu/server-loancore/system-design-docs/raw/master/%E4%BA%A4%E6%98%93%E6%94%AF%E4%BB%98%E8%BF%AD%E4%BB%A3%E8%AE%BE%E8%AE%A1/sprint17/paymentcore%E6%94%AF%E4%BB%98%E6%B5%81%E7%A8%8B%E7%BB%86%E5%8C%96/image-20190226141113337.png">
 * paymentcore 优化V1.2</a>
 * </li>
 * <li>
 * 用户卡支付流程图参考：
 * <a href="http://gitlab.caijj.net/yanfayibu/server-loancore/system-design-docs/raw/master/%E4%BA%A4%E6%98%93%E6%94%AF%E4%BB%98%E8%BF%AD%E4%BB%A3%E8%AE%BE%E8%AE%A1/sprint17/paymentcore%E6%94%AF%E4%BB%98%E6%B5%81%E7%A8%8B%E7%BB%86%E5%8C%96/image-20190226141113337.png">
 * 用户支付（银行卡扣款）流程</a>
 * </li>
 * </ol>
 *
 * @author Gintoki-97
 * @version 2019-03-08
 */
@Component
public class UserPayResolver extends AbstractCommonPayResolver implements IPayResolver {

    @Autowired
    private CryptoUtil cryptoUtil;

    @Autowired
    private PaymentFeignDelegate paymentRpc;

    @Override
    public PayResultBo pay(PayParams payParams) {

        UserPayReq userPayReq = JSON.parseObject(payParams.getPayInfo(), UserPayReq.class);
        final String payTradeNo = payParams.getPayTradeNo();
        userPayReq.setBizSerial(payTradeNo);

        // ~ Encrypt the message body (user pay request parameter in app@payment)
        Map<String, Object> map = cryptoUtil.encryptBody(
                (JSONObject) JSON.toJSON(userPayReq), userPayReq.getBizCode());

        PaymentCipherReq paymentCipherReq = PaymentCipherReq.builder()
                .bizCode(userPayReq.getBizCode())
                .context(String.valueOf(map.get("context")))
                .version(String.valueOf(map.get("version")))
                .build();
        PaymentResultResp paymentResultResp = paymentRpc.userPay(paymentCipherReq);

        PayResultCode payResultCode = pcFunctions.convertResultCode(paymentResultResp);
        JSONObject payDigest = null;
        if (PayResultCode.isFinalStatus(payResultCode)) {
            payDigest = (JSONObject) JSON.toJSON(paymentResultResp);
        }

        return PayResultBo.builder()
                .message(Objects.isNull(paymentResultResp) ? null : paymentResultResp.getMessage())
                .backendBizNo(Objects.isNull(paymentResultResp) ? null : paymentResultResp.getTransSerial())
                .payTradeNo(payTradeNo)
                .payDigest(payDigest)
                .payResultCode(payResultCode).build();
    }

    @Override
    public PayResultBo getPayResult(PayTradeBo payTradeBo) {

        UserPayReq userPayReq = JSON.parseObject(payTradeBo.getPayInfo(), UserPayReq.class);
        return pcFunctions.getPayResult(userPayReq.getBizCode(), payTradeBo.getPayTradeNo());
    }
}