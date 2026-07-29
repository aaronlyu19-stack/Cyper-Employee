package cn.caijiajia.payment.service.paychannel.lianlianpay.client.util.inner;

import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.constants.LlPayInnerStatus;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.resp.InstantPayConfirmInnerResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.resp.InstantPayResultInnerResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.resp.InstantPaySubmitInnerResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayConfirmResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayResultResp;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp.InstantPayToCorporateResp;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Enums;

/**
 * @author liMingLiang
 * @date 2019/9/2
 */
public class InnerRespBuilder {

    private InnerRespBuilder() {
    }

    public static InstantPayToCorporateResp buildInstantPayToCorporateForNeedConfirmResp(InstantPaySubmitInnerResp innerResp) {
        return InstantPayToCorporateResp.builder()
            .retCode(innerResp.getRetCode())
            .retMsg(innerResp.getRetMsg())
            .backendOrderNo(innerResp.getBackendOrderNo())
            .needConfirm(true)
            .status(PayStatus.UNKNOWN)
            .confirmCode(innerResp.getConfirmCode())
            .build();
    }

    public static InstantPayToCorporateResp buildInstantPayToCorporateNormalResp(InstantPaySubmitInnerResp innerResp) {
        return InstantPayToCorporateResp.builder()
            .retCode(innerResp.getRetCode())
            .retMsg(innerResp.getRetMsg())
            .backendOrderNo(innerResp.getBackendOrderNo())
            .needConfirm(false)
            .status(PayStatus.UNKNOWN)
            .confirmCode(null)
            .build();
    }

    public static InstantPayConfirmResp buildInstantPayConfirmNormalResp(InstantPayConfirmInnerResp innerResp) {
        return InstantPayConfirmResp.builder()
            .retCode(innerResp.getRetCode())
            .retMsg(innerResp.getRetMsg())
            .status(PayStatus.UNKNOWN)
            .backendOrderNo(innerResp.getBackendOrderNo())
            .build();
    }

    public static InstantPayResultResp buildInstantPayResultResp(InstantPayResultInnerResp innerResp) {
        InstantPayResultResp resp = InstantPayResultResp.builder()
            .retCode(innerResp.getRetCode())
            .retMsg(innerResp.getRetMsg())
            .backendOrderNo(innerResp.getBackendOrderNo())
            .memo(innerResp.getMemo())
            .settleDate(innerResp.getSettleDate())
            .build();
        if (innerResp.getResultPay() == null) {
            innerResp.setResultPay(LlPayInnerStatus.LOCAL_NOT_FOUND.name());
        }
        resp.setResultPay(Enums.getIfPresent(LlPayInnerStatus.class, innerResp.getResultPay()).toJavaUtil().orElseThrow(
            () -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.LIANLIAN_RESULT_STATUS_NOT_IDENTIFY, JSON.toJSONString(innerResp))));
        return resp;
    }
}
