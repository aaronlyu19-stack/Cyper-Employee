package cn.caijiajia.payment.service.paychannel.kuaiqianpay.util;

import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.exception.KqRespErrorException;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.exception.KqRespErrorMsg;
import cn.caijiajia.tradecommon.tradebase.inf.IErrorRepCode;

/**
 * @author limingliang
 */
public class KqExceptionUtils {

    private KqExceptionUtils() {
    }

    public static KqRespErrorException newServerExceptionWithDevMsg(IErrorRepCode errorRspCode, KqRespErrorMsg msg) {
        return new KqRespErrorException(errorRspCode.getCode(), errorRspCode.getMsg(), msg);
    }
}
