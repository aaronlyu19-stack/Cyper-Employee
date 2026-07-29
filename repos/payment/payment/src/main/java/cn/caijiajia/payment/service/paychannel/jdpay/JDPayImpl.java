package cn.caijiajia.payment.service.paychannel.jdpay;

import cn.caijiajia.jdpay.constant.JDPayContants;
import cn.caijiajia.payment.common.configuration.entity.ChannelCallBackInfoConfig;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.channel.BaseService;
import cn.caijiajia.payment.service.common.channel.ThirdPartyChannelService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.jdpay.client.IJdPayDelegatorService;
import cn.caijiajia.payment.service.paychannel.jdpay.client.impl.JdPayProxyServiceImpl;
import cn.caijiajia.payment.service.paychannel.jdpay.service.JdPayConfigAdapter;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.httpclientadapter.path.PayChannelPathUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class JDPayImpl extends BaseService implements ThirdPartyChannelService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Resource(type = JdPayProxyServiceImpl.class)
    private IJdPayDelegatorService jdPayDelegatorService;

    @Autowired
    private JDPayTransService jDPayTransService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private Configs configs;

    @Autowired
    private JdPayConfigAdapter jdPayConfigAdapter;

    @Autowired
    private PaymentTransService paymentTransService;

    private static final String TRADE_NOT_EXIST = "TRADE_NOT_EXIST";

    @Override
    public TransResult getPayResult(PaymentTrans paymentTrans) {
        TransResult result = new TransResult();
        String message = "";
        String tradeMsg = null;
        TransResultStatus transState = TransResultStatus.UNKNOWN;
        Integer code = null;
        String transResultCode = "";
        try {
            Map<String, String> baseParamMap = jdPayConfigAdapter.jdPayConfigOfMerchantId(paymentTrans.getThirdPartyMerchId());
            baseParamMap.put("url", PayChannelPathUtils.jdPayMerchPayQuery());
            Map<String, String> paramMap = new HashMap<>();
            paramMap.put("mock_flag", "merchant");
            paramMap.put("request_datetime", DateUtil.getStringDate());
            paramMap.put("out_trade_no", paymentTrans.getThirdPartyMerchSerial());
            paramMap.put("trade_type", "T_AGD");
            paramMap.put("customer_no", baseParamMap.get("customer_no"));
            paramMap.put("merchant_no", baseParamMap.get("merchant_no"));
            Map<String, String> responseMap = jdPayDelegatorService.query(paramMap, baseParamMap);
            if (responseMap != null && responseMap.get("response_code") != null) {
                String tradeStatus = responseMap.get("trade_status");
                if (JDPayContants.TRADE_FINI.equals(tradeStatus)) {
                    //交易成功
                    transState = TransResultStatus.SUCCESS;
                    try {
                        code = Integer.valueOf(responseMap.get("response_code"));
                    } catch (Exception e) {
                        log.warn("JDPayImpl getPayResult code={} convert error", responseMap.get("response_code"), e);
                    }
                } else if (JDPayContants.TRADE_CLOS.equals(tradeStatus) || JDPayContants.TRADE_REFU.equals(tradeStatus)) {
                    transState = TransResultStatus.FAILED;
                    code = ErrorResponseConstants.TRANS_FAILED_CODE;
                }
                if (TRADE_NOT_EXIST.equals(responseMap.get("response_code"))) {
                    if (retryNotFound(paymentTrans)) {
                        transState = TransResultStatus.FAILED;
                        code = ErrorResponseConstants.TRANS_FAILED_CODE;
                        message = ErrorResponseConstants.TRANS_FAILED_MESSAGE;
                    }
                }
                tradeMsg = responseMap.get("trade_respmsg");
                transResultCode = responseMap.get("response_code");
            }

        } catch (Exception e) {
            PAY_LOG.error(e, "京东获取交易结果异常");
        }
        if (StringUtils.isEmpty(paymentTrans.getResult()) || !paymentTrans.getResult().equals(transState.toString())) {
            paymentTransService.updatePaymentTrans(paymentTrans.getOrderNo(), tradeMsg, transState, code);

            // 更新流水表
            TransLog transLog = new TransLog();
            transLog.setTransSerial(paymentTrans.getOrderNo());
            transLogService.updateTransLog(transLog, tradeMsg, transState, code);
        }

        result.setTransSerial(String.valueOf(paymentTrans.getOrderNo()));
        result.setCode(code);
        result.setMessage(message);
        result.setResult(transState);
        result.setTransResultCode(transResultCode);
        return result;
    }

    private boolean retryNotFound(PaymentTrans paymentTrans) {
        DateTime createdTime = new DateTime(paymentTrans.getCreatedAt());
        DateTime now = new DateTime();
        if (configs.getJdTradeNotFoundTime() != null) {
            return createdTime.plusMinutes(configs.getJdTradeNotFoundTime()).isBefore(now);
        } else {
            return false;
        }
    }

    @Override
    public void initUserTransLog(TransLog transLog, String merchId) {
        transLog.setMerchSerial(jDPayTransService.querySerialNo());
    }

    @Override
    public boolean isSupportV2(UserPayForm form) {
        return true;
    }

    private String getRemark(MerchPayForm form){
        if( StringUtils.isNotEmpty(form.getRemark())){
            return form.getRemark();
        }
        return configs.getJdMerchPayTradeSubject();
    }

    @Override
    public ThirdPartyChannel getChannel() {
        return ThirdPartyChannel.JDPAY;
    }

    @Override
    public ThirdPartyChannel getRealChannel() {
        return ThirdPartyChannel.JDPAY;
    }

}
