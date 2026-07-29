package cn.caijiajia.payment.service.paychannel.baidupay;

import cn.caijiajia.payment.bo.baidupay.BaiduRequestBo;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.global.constants.PayLogKeyWord;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.master.TradeOperateLogMapper;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.baidupay.payconfig.BaiduConfigAdapter;
import cn.caijiajia.payment.util.MoneyUtil;
import cn.caijiajia.payment.util.PayLog;
import com.google.common.collect.Lists;
import com.thoughtworks.xstream.XStream;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;

/**
 * @author LiLinZhi
 * @date 2018-03-28 下午6:23
 */
@Slf4j
@Service
public class BaiduPayCommonService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private BaiduPayService baiduPayService;

    @Autowired
    private BaiduConfigAdapter baiduConfigAdapter;

    private static final String pattern = "yyyyMMddHHmmss";

    private static final String SUCCESS_RESULT = "<html><head>" +
            "<meta name=\"VIP_BFB_PAYMENT\" content=\"BAIFUBAO\">" +
            "</head>" +
            "<body>" +
            "<br> SUCCESS </br>" +
            "</body></html>";

    /**
     * 支付回调方法: 快捷和支付同一个方法
     */
    public String receiveRepayCallBack(HttpServletRequest request) {
        String requestQueryString = request.getQueryString();
        String merchId = request.getParameter("sp_no");
        String payTime = request.getParameter("pay_time");
        String payResult = request.getParameter("pay_result");
        String merchSerial = request.getParameter("order_no");
        String thirdPartySerial = request.getParameter("bfb_order_no");

        Integer feeAmount = null;
        Integer totalAmount = null;
        if (request.getParameter("fee_amount") != null) {
            feeAmount = Integer.valueOf(request.getParameter("fee_amount"));
        }
        if (request.getParameter("total_amount") != null) {
            totalAmount = Integer.valueOf(request.getParameter("total_amount"));
        }

        if (StringUtils.isNotBlank(payResult) && "1".equals(payResult)) {
            TransLog transLog = transLogService.getUsePayTransLogByMerchSerial(merchSerial, merchId,
                    Lists.newArrayList(ThirdPartyChannel.BAIDUFULLCARDPAY.toString(), ThirdPartyChannel.BAIDUPROXYPAY.toString()));
            if (transLog != null && TransResultStatus.UNKNOWN.toString().equals(transLog.getResult())) {
                BaiduRequestBo baiduRequestBo = baiduConfigAdapter.baiduPayConfigOfMerchantId(transLog.getMerchId());
                if (!callbackValidation(requestQueryString, baiduRequestBo.getSignKey())) {
                    return "验签失败";
                }

                if (!transLog.getAmount().equals(totalAmount)) {
                    return "回调金额与扣款金额不一致";
                }

                callbackUpdateTransLog(transLog, payTime, thirdPartySerial, feeAmount);
            }
        }

        return SUCCESS_RESULT;
    }

    private boolean callbackValidation(String requestQueryString, String key) {
        boolean isValid = false;
        try {
            String response = java.net.URLDecoder.decode(requestQueryString, "gbk");
            if (!baiduPayService.validationCheck(response, key)) {
                PAY_LOG.info(PayLogKeyWord.WARN_SUPPRESS + " validation check failed");
            }
            isValid = true;
        } catch (Exception e) {
            log.warn("decode baidu pay return result failed", e);
        }
        return isValid;
    }

    /**
     * 不更新交易结果,先统计
     */
    private void callbackUpdateTransLog(TransLog transLog, String payTime, String thirdPartySerial, Integer feeAmount) {
        DateTimeFormatter format = DateTimeFormat.forPattern(pattern);
        TransLog updateTransLog = new TransLog();
        updateTransLog.setTransSerial(transLog.getTransSerial());
        updateTransLog.setThirdPartySerial(thirdPartySerial);
        updateTransLog.setFee(MoneyUtil.fenInteger2YuanBigDecimal(feeAmount));
        updateTransLog.setThirdPartyPayTime(DateTime.parse(payTime, format).toDate());
        transLogMapper.updateByPrimaryKeySelective(updateTransLog);
    }

}
