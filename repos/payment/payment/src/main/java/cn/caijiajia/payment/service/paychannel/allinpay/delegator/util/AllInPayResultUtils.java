package cn.caijiajia.payment.service.paychannel.allinpay.delegator.util;

import cn.caijiajia.payment.common.configuration.entity.PaymentAllinpayTradeStatus;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.allinpay.constants.AllInPayBaseConstants;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;

import java.util.Date;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-04-03
 */
@Slf4j
public class AllInPayResultUtils {

    private static final PayLog PAY_LOG = PayLog.of(log);
    private static final String TRANS = "TRANS";
    private static final String INFO = "INFO";

    private AllInPayResultUtils() {
    }

    /**
     * 解析结果
     * 1.成功的结果  retcode1 和 retcode2 同时为 0000。
     * infoCode 为 0000，retcode2 为 4000 表示付款跨行交易已发到银行处理，如果交易没 有退票则黙认成功
     * 2.处理中，待查
     * infoCode 为 2000、2001、2003、2005、2007、2008 、1000、1001中任意一个值时
     * 3.失败的
     * infoCode 0001、0002、1002、1999、2002、2004、2006 中的任意一个
     * retcode1 和 retcode2 相等，并且为“通联反馈码”列表中的值
     * retcode1 为 0000，并且 retcode2 为“通联反馈码”列表中的值
     * 1002 为未查询到交易，需要hold一段时间
     */
    public static TransResult convertResult(String infoCode, String transCode, Date launchTime, Configs configs) {
        if (StringUtils.equals("4000", infoCode)) {
            PAY_LOG.warn(null, "「ChannelConfig优化」通联交易结果查询时，出现了info状态码为4000");
        }
        TransResult result = new TransResult();
        TransResultStatus transState;
        String message = null;

        Map<String, Map<String, PaymentAllinpayTradeStatus>> responseStatus = configs.getAllinPayResponseStatus();
        Map<String, PaymentAllinpayTradeStatus> infoStatus = responseStatus.get(INFO);
        Map<String, PaymentAllinpayTradeStatus> transStatus = responseStatus.get(TRANS);
        PaymentAllinpayTradeStatus info = infoStatus.get(infoCode);
        PaymentAllinpayTradeStatus trans = transStatus.get(transCode);
        if (info != null && TransResultStatus.SUCCESS.toString().equals(info.getStatus())
                && trans != null && TransResultStatus.SUCCESS.toString().equals(trans.getStatus())) {
            // 交易成功
            transState = TransResultStatus.SUCCESS;
            message = info.getMsg();
        } else if (info != null && TransResultStatus.UNKNOWN.toString().equals(info.getStatus())) {
            transState = TransResultStatus.UNKNOWN;
            message = ErrorResponseConstants.PROCESSING_MESSAGE;
        } else if (isFailedResult(infoCode, transCode, info, trans)) {
            if (AllInPayBaseConstants.TRANS_RESULT_NOT_FOUND_RESP_CODE.equals(infoCode) && retryNotFound(launchTime, configs)) {
                //未查到交易
                transState = TransResultStatus.UNKNOWN;
                message = ErrorResponseConstants.PROCESSING_MESSAGE;
            } else {
                transState = TransResultStatus.FAILED;
                if (trans != null) {
                    message = trans.getMsg();
                }
                if (message == null && info != null) {
                    message = info.getMsg();
                }
            }
        } else {
            transState = TransResultStatus.UNKNOWN;
            message = ErrorResponseConstants.PROCESSING_MESSAGE;
        }

        result.setMessage(message);
        result.setResult(transState);
        return result;
    }

    private static boolean isFailedResult(String infoCode, String transCode, PaymentAllinpayTradeStatus info, PaymentAllinpayTradeStatus trans) {
        return (infoCode != null && infoCode.equals(transCode) && trans != null && TransResultStatus.FAILED.toString().equals(trans.getStatus()))
                || ("0000".equals(infoCode) && trans != null && TransResultStatus.FAILED.toString().equals(trans.getStatus()))
                || info != null && TransResultStatus.FAILED.toString().equals(info.getStatus());
    }

    private static boolean retryNotFound(Date launchTime, Configs configs) {
        DateTime createdTime = new DateTime(launchTime);
        if (configs.getAllinTradeNotFoundTime() != null) {
            return createdTime.plusMinutes(configs.getAllinTradeNotFoundTime()).isAfterNow();
        } else {
            return false;
        }
    }
}
