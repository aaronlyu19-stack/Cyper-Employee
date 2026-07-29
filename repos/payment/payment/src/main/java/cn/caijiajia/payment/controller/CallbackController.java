package cn.caijiajia.payment.controller;

import cn.caijiajia.payment.common.constant.BizLogMonitorConstant;
import cn.caijiajia.payment.common.constant.ReadOldTableDataStatisticsLog;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.paychannel.AppPayService;
import cn.caijiajia.payment.service.common.paychannel.nowpay.client.NowPayDelegator;
import cn.caijiajia.payment.service.paychannel.baidupay.BaiduPayCommonService;
import cn.caijiajia.payment.service.paychannel.jdpay.JDPayTransService;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.Optional;

/**
 * @author roderickwang
 */
@Slf4j
@RestController
public class CallbackController {

    @Autowired
    private AppPayService appPayService;

    @Autowired
    private BaiduPayCommonService baiduPayCommonService;

    @Autowired
    private NowPayDelegator nowPayDelegator;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private JDPayTransService jdPayTransService;

    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/nowPayCallBack", method = RequestMethod.POST)
    public String nowPayCallBack(@RequestBody String body) {
        Map<String, String> resultMap = nowPayDelegator.validateDecodeResultByVersion(body);
        String merchSerial = resultMap.get("mhtOrderNo");

        // todo-gzz: 订单表逻辑的订单，merchSerial 是 以 "nowpay"
        if (!StringUtils.isBlank(merchSerial)) {
            // 订单表
            Optional<PaymentTransInfo> paymentTransInfoOpt = paymentTransRepository.getOneByThirdPartyMerchSerial(merchSerial, TransType.USER_PAY, ThirdPartyChannel.NowPay);
            if (paymentTransInfoOpt.isPresent()) {
                // 走订单表逻辑
                log.info("CallbackController nowPayCallBack paymentTrans merchSerial={}", merchSerial);
                return appPayService.callbackUserpayPaymentTrans(resultMap);
            }
            log.warn("支付宝回调失败!, merchSerial={}", merchSerial);

            return "success=N";
        }

        // todo-gzz: 后续根据日志是否有打印判断是否有调用
        log.info(ReadOldTableDataStatisticsLog.OLD_BIZ_LOG_PRE + "CallbackController nowPayCallBack transSerial={}", merchSerial);
        return appPayService.callbackUserpay(resultMap);
    }

    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/wxPayCallBack", method = RequestMethod.POST)
    public String wxPayCallBack(@RequestBody String requestXml) {
        return appPayService.wxPayCallBack(requestXml);
    }

    /**
     * 百度全要素快捷支付结果回调接口
     *
     * @param request
     * @return
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value="/baiduFullCardCallBack", method=RequestMethod.GET)
    public String baiduFullCardCallBack(@SpringQueryMap HttpServletRequest request){
        return baiduPayCommonService.receiveRepayCallBack(request);
    }

    /**
     * 京东代付结果回调
     *
     * @param body
     * @return
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/jdMerchPayCallBack", method = RequestMethod.POST)
    public String jdMerchPayCallBack(@RequestBody String body) {
        // 处理京东回调结果
        return jdPayTransService.jdMerchPayCallBack(body);
    }

}
