package cn.caijiajia.payment.service.paychannel.kuaiqianpay.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants.TradeStatus;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.util.function.Consumer;

/**
 * @author liMingLiang
 * @date 2019-05-23
 */
public class KuaiQianUtils {

    private KuaiQianUtils() {
    }

    public static void calcResult(TradeStatus status, Consumer<TransResultStatus> consumer) {
        switch (status) {
            case SUCCESS:
                consumer.accept(TransResultStatus.SUCCESS);
                return;
            case FAILED:
                consumer.accept(TransResultStatus.FAILED);
                return;
            case UNKNOWN:
                consumer.accept(TransResultStatus.UNKNOWN);
                return;
            default:
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.KUAIQIAN_RESPONSE_PARAMETER_ERROR, "「响应状态异常」" + JSON.toJSONString(status));
        }
    }

    public static void assembleTransLogForNonFullPayout(TransLog transLog, String nonFullPayoutFlag, Long realPayAmount, TransLogInfo transLogInfo) {
        JSONObject extend = fetchExtendByTransLog(transLog);
        transLogInfo.setExtend(extend);
        extend.put("nonFullPayoutFlag", nonFullPayoutFlag);
        Long payAmount = calcNonFullPayoutAmount(transLog.getAmount(), nonFullPayoutFlag, realPayAmount);
        if (payAmount != null && payAmount.intValue() != transLog.getAmount()) {
            extend.put("rawRepayAmount", transLog.getAmount());
            transLogInfo.setAmount(payAmount.intValue());
            transLog.setAmount(payAmount.intValue());
        }
    }

    /**
     * 计算非足额代扣的金额，若未开启非足额代扣，则返回空
     */
    private static Long calcNonFullPayoutAmount(Integer amount, String nonFullPayoutFlag, Long payAmount) {
        if (StringUtils.isBlank(nonFullPayoutFlag)) {
            return null;
        }
        if (payAmount == null) {
            return null;
        }
        if (StringUtils.equals(nonFullPayoutFlag, "1") || StringUtils.equals(nonFullPayoutFlag, "2")) {
            if (NumberUtils.compare(amount, payAmount) != 0) {
                return payAmount;
            }
        }
        return null;
    }

    private static JSONObject fetchExtendByTransLog(TransLog transLog) {
        JSONObject extend = JSON.parseObject(transLog.getExtend());
        if (extend == null) {
            extend = new JSONObject();
        }
        return extend;
    }
}
