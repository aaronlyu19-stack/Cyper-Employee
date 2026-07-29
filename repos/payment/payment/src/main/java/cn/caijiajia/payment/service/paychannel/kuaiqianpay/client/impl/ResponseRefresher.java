package cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.impl;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants.TradeStatus;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp.ContractSignResp;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp.ContractUserPayResultResp;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp.ContractVerifyResp;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp.UserPayResultResp;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Set;
import java.util.function.Consumer;

/**
 * @author liMingLiang
 * @date 2019-05-17
 */
@Slf4j
class ResponseRefresher {

    // 去除超时 "68" 置UNKNOWN以 txnStatus状态为准
    private static final Set<String> HANG_UP_RESP_CODE_SET = Sets.newHashSet(Lists.newArrayList("C0"));

    private ResponseRefresher() {
    }

    public static void run(ContractSignResp resp) {
        simpleRefreshStatus(resp.getRespCode(), resp::setStatus);
    }

    public static void run(ContractVerifyResp resp) {
        simpleRefreshStatus(resp.getRespCode(), resp::setStatus);
    }

    private static void simpleRefreshStatus(String respCode, Consumer<TradeStatus> consumer) {
        if (StringUtils.equals(respCode, "00")) {
            consumer.accept(TradeStatus.SUCCESS);
        } else {
            consumer.accept(TradeStatus.FAILED);
        }
    }

    static void run(ContractUserPayResultResp resp) {
        if (!StringUtils.equals(resp.getVoidFlag(), "0")) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.KUAIQIAN_RESPONSE_PARAMETER_ERROR, "「协议支付扣款交易被撤销」" + resp);
        }
        refreshResultStatus(resp.getTxnStatus(), resp::setStatus, resp);
        if (HANG_UP_RESP_CODE_SET.contains(resp.getRespCode())) {
            resp.setStatus(TradeStatus.UNKNOWN);
        }
    }

    static void run(UserPayResultResp resp) {
        if (!StringUtils.equals(resp.getVoidFlag(), "0")) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.KUAIQIAN_RESPONSE_PARAMETER_ERROR, "「扣款交易被撤销」" + resp);
        }
        refreshResultStatus(resp.getTxnStatus(), resp::setStatus, resp);
        if (HANG_UP_RESP_CODE_SET.contains(resp.getRespCode())) {
            resp.setStatus(TradeStatus.UNKNOWN);
        }
    }

    private static void refreshResultStatus(String statusCode, Consumer<TradeStatus> refreshConsumer, Object devObj) {
        switch (statusCode) {
            case "S":
                refreshConsumer.accept(TradeStatus.SUCCESS);
                break;
            case "F":
                refreshConsumer.accept(TradeStatus.FAILED);
                break;
            case "P":
                refreshConsumer.accept(TradeStatus.UNKNOWN);
                break;
            default:
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.KUAIQIAN_RESPONSE_PARAMETER_ERROR, "「响应状态码不存在」" + JSON.toJSONString(devObj));
        }
    }
}
