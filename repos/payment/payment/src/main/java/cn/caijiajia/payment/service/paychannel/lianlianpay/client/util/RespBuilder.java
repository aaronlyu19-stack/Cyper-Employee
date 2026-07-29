package cn.caijiajia.payment.service.paychannel.lianlianpay.client.util;

import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.resp.InstantPayConfirmInnerResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.resp.InstantPayResultInnerResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.resp.InstantPaySubmitInnerResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayConfirmResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayResultResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayToCorporateResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.util.inner.InnerRespBuilder;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableSet;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
public class RespBuilder {

    private static final String COMMON_SUCCESS_RET_CODE = "0000";
    private static final ImmutableSet<String> NEED_CONFIRM_RET_CODE = ImmutableSet.of("4002", "4003", "4004");

    private RespBuilder() {
    }

    public static InstantPayToCorporateResp buildInstantPayToCorporateResp(String respStr, String publicKey) {
        InstantPaySubmitInnerResp innerResp = JSON.parseObject(respStr, InstantPaySubmitInnerResp.class);
        LlPayChecker.checkSign(respStr, publicKey, innerResp.getSign());
        if (StringUtils.equals(COMMON_SUCCESS_RET_CODE, innerResp.getRetCode())) {
            return InnerRespBuilder.buildInstantPayToCorporateNormalResp(innerResp);
        }
        if (NEED_CONFIRM_RET_CODE.contains(innerResp.getRetCode())) {
            Args.notBlank(innerResp.getConfirmCode(), "确认码不能为空");
            return InnerRespBuilder.buildInstantPayToCorporateForNeedConfirmResp(innerResp);
        }
        return InnerRespBuilder.buildInstantPayToCorporateNormalResp(innerResp);
    }

    public static InstantPayConfirmResp buildInstantPayConfirmResp(String respStr, String publicKey) {
        InstantPayConfirmInnerResp innerResp = JSON.parseObject(respStr, InstantPayConfirmInnerResp.class);
        LlPayChecker.checkSign(respStr, publicKey, innerResp.getSign());
        return InnerRespBuilder.buildInstantPayConfirmNormalResp(innerResp);
    }

    public static InstantPayResultResp buildInstantPayResultResp(String respStr, String publicKey) {
        InstantPayResultInnerResp innerResp = JSON.parseObject(respStr, InstantPayResultInnerResp.class);
        LlPayChecker.checkSign(respStr, publicKey, innerResp.getSign());
        InstantPayResultResp resp = InnerRespBuilder.buildInstantPayResultResp(innerResp);
        resp.setStatus(LlPayClientUtils.convertToPayStatus(resp.getResultPay()));
        return resp;
    }
}
