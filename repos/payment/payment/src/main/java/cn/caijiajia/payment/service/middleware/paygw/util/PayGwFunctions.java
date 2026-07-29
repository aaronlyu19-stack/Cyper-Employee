package cn.caijiajia.payment.service.middleware.paygw.util;

import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwcommon.base.GateWayMessageResponse;
import cn.caijiajia.fundgwcommon.bo.MessageResponseHead;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.domain.bo.common.paygw.FundGwSendReq;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.LogPayLoadHttp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2019/10/21
 */
@Slf4j
@Service
public class PayGwFunctions {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private PaymentConfigFunctions configFunctions;

    public void printLog(FundGwSendReq req, GateWayMessageRequest request, GateWayMessageResponse response, MessageResponseHead responseHead) {
        if (suppressError(responseHead)) {
            PAY_LOG.warn(null, LogPayLoadHttp.of(ErrorRspCodeEnum.RPC_FUND_GW_RESPONSE_ERROR.getMsg() + "「" + req.getApiDesc() + "」", request, response));
        } else {
            PAY_LOG.error(null, LogPayLoadHttp.of(ErrorRspCodeEnum.RPC_FUND_GW_RESPONSE_ERROR.getMsg() + "「" + req.getApiDesc() + "」", request, response));
        }
    }

    public void printLog(CjjClientException e, Object obj) {
        if (ErrorRspCodeEnum.RPC_FUND_GW_RESPONSE_ERROR.getMsg().equals(e.getMessage())) {
            PAY_LOG.infoWithException(e, obj);
        } else {
            PAY_LOG.error(e, obj);
        }
    }

    private boolean suppressError(MessageResponseHead responseHead) {
        if (StringUtils.isNotBlank(responseHead.getErrorStr())) {
            if (configFunctions.payGwSuppressErrorMsgStream().anyMatch(msg -> StringUtils.contains(responseHead.getErrorStr(), msg))) {
                return true;
            }
        }
        return false;
    }
}
