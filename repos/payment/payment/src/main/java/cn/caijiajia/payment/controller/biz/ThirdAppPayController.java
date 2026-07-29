package cn.caijiajia.payment.controller.biz;

import cn.caijiajia.payment.common.constant.BizLogMonitorConstant;
import cn.caijiajia.payment.common.constant.inner.InterfaceVersionConstant;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.common.req.WechatTransferReq;
import cn.caijiajia.payment.common.resp.WechatTransferResp;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayRefundForm;
import cn.caijiajia.payment.service.common.paychannel.AppPayService;
import cn.caijiajia.payment.service.common.paychannel.wechat.WechatService;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Map;

/**
 * Created by roderickWang on 2/22/17.
 */
@Slf4j
@RestController
public class ThirdAppPayController {

    @Autowired
    private AppPayService appPayService;

    @Autowired
    private WechatService wechatService;

    /**
     * 微信，支付宝 sdk 支付，对应的查询接口为/searchLog
     *
     * todo 后续迁移到 getAppPayParamsV3 接口
     * @param form
     * @return
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/getAppPayParams", method = RequestMethod.GET)
    @Deprecated
    public Map<String, String> getPayParams(@SpringQueryMap ThirdPayParamsForm form) {
        return appPayService.getPayParams(form);
    }

    /**
     * 微信，支付宝 sdk 支付，对应的查询接口为/searchLog
     * 与上getAppPayParams区别
     * 把原 获取bizSerial流水号接口：queryChannelSerialNo 和 上getAppPayParams 接口合并
     * 目前只更改了微信渠道，由于上游对使用支付宝支付场景未做改造所以支付宝逻辑和 getAppPayParams 相同
     *
     * todo 后续迁移到 getAppPayParamsV3 接口
     * @param form
     * @return
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/getAppPayParamsV2", method = RequestMethod.POST)
    @Deprecated
    public Map<String, String> getPayParamsV2(@Valid @RequestBody ThirdPayParamsForm form) {
        return appPayService.getPayParamsV2(form);
    }

    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/getAppPayParamsV3", method = RequestMethod.POST)
    public Map<String, String> getAppPayParamsV3(@Valid @RequestBody ThirdPayParamsForm form) {
        form.setInterfaceVersion(InterfaceVersionConstant.APP_PAY_PARAMS_V3);
        return appPayService.getPayParams(form);
    }

    /**
     * 支付宝退款
     *  场景：会员使用支付宝主动购买，然后原路退回
     * @param form
     * @return
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/appPayRefund", method = RequestMethod.POST)
    public TransResult appPayRefund(@Valid @RequestBody AppPayRefundForm form) {
        return appPayService.appPayRefund(form);
    }

    /**
     * 支付宝退款结果查询
     *
     * @param form
     * @return
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/syncRefund", method = RequestMethod.GET)
    public TransResult syncRefund(@SpringQueryMap AppPayRefundForm form) {
        return appPayService.syncRefund(form);
    }

    /**
     * 微信企业支付到零钱，通过searchLog 同步交易结果
     *
     * @param wechatTransferReq
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/wechat/transfers",method = RequestMethod.POST)
    public WechatTransferResp wechatTransfers (@RequestBody @Valid WechatTransferReq wechatTransferReq){
       return wechatService.transfer(wechatTransferReq);
    }

}
