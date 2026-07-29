package cn.caijiajia.payment.service.common.callback;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.userpay.app.AppPayCallback;
import cn.caijiajia.payment.service.common.paychannel.AppPayService;
import cn.caijiajia.payment.service.common.paychannel.constants.ThirdAppPayEnum;
import cn.caijiajia.payment.service.common.producer.PaymentProducer;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * APP支付回调服务
 * 处理SDK支付结果消息发送
 *
 * @date 2026-03-05
 */
@Slf4j
@Service
public class AppPayCallbackService {

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Autowired
    private PaymentProducer paymentProducer;

    /**
     * 发送SDK支付结果消息
     *
     * @param entityTypeEnum 主体类型
     * @param bizSerial      业务流水号
     * @param realChannel    真实支付渠道
     */
    public void sendAppPayCallback(EntityTypeEnum entityTypeEnum, String bizSerial, ThirdPartyChannel realChannel) {
        TransLogInfo transLogInfo = mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(
                entityTypeEnum, bizSerial, realChannel, TransType.USER_PAY);

        if (transLogInfo == null) {
            log.warn("sendAppPayCallback transLog is null, bizSerial={}, realChannel={}", bizSerial, realChannel);
            return;
        }

        AppPayCallback appPayCallback = buildAppPayCallback(transLogInfo);
        paymentProducer.sendAppPayCallback(appPayCallback);
    }

    /**
     * 构建AppPayCallback对象
     *
     * @param transLogInfo 交易日志信息
     * @return AppPayCallback
     */
    private AppPayCallback buildAppPayCallback(TransLogInfo transLogInfo) {
        AppPayCallback appPayCallback = new AppPayCallback();
        appPayCallback.setBizSerial(transLogInfo.getBizSerial());
        appPayCallback.setTransResult(transLogInfo.getResult().name());
        appPayCallback.setTransSerial(transLogInfo.getTransSerial());

        AppPayCallback.PayPassBack payPassBack = new AppPayCallback.PayPassBack();
        payPassBack.setBizCode(transLogInfo.getBizCode());
        payPassBack.setUid(transLogInfo.getUid());
        payPassBack.setAmount(transLogInfo.getAmount());
        payPassBack.setAppPayChannel(transLogInfo.getThirdPartyChannel());
        payPassBack.setSubAppPayChannel(getSubChannel(transLogInfo));
        payPassBack.setStagePlanList(null);

        appPayCallback.setPayPassBack(payPassBack);
        return appPayCallback;
    }

    /**
     * 获取子渠道
     * WeChat：1432244702商户号规则－WeChat; 其它商户号规则－WeChat_商户号
     *
     * @param transLogInfo 交易日志信息
     * @return 子渠道标识
     */
    private String getSubChannel(TransLogInfo transLogInfo) {
        if (!ThirdAppPayEnum.WeChat.toString().equals(transLogInfo.getThirdPartyChannel())) {
            return null;
        }

        if (AppPayService.SHUHE_WECHAT_MERCHANT_ID.equals(transLogInfo.getMerchId())) {
            return AppPayService.WE_CHAT_PAY_CHANNEL;
        }

        return AppPayService.WE_CHAT_PAY_CHANNEL + "_" + transLogInfo.getMerchId();
    }
}
