package cn.caijiajia.payment.service.common.event.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransResultExtendKeys;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.EventHandleResult;
import cn.caijiajia.payment.domain.bo.common.event.UserPaySDKResultEventInput;
import cn.caijiajia.payment.domain.bo.userpay.LedgerAccountInput;
import cn.caijiajia.payment.domain.bo.userpay.UserPayQueryBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayQueryResultBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayResultMsg;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.SupportEventHandler;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.event.IEventHandler;
import cn.caijiajia.payment.service.common.producer.PaymentProducer;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
import com.google.common.base.Optional;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.Valid;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 支付宝 APP 支付结果同步
 *
 * @date 2021-09-15 18:24
 */
@Slf4j
@Service
@SupportEventHandler(EventHandlerTypeEnum.USER_PAY_SDK_RESULT)
public class UserPaySDKResultHandler implements IEventHandler {

    private static final String EVENT_DATA_KEY_PAYMENT_TRANS_ORDER_NO = "paymentTransOrderNo";
    private static final String EVENT_DATA_KEY_PAYMENT_TRANS_BIZ_SERIAL = "bizSerial";
    // 分账信息
    private static final String EVENT_DATA_KEY_MUL_SHARE_INFO_JSON = "mulShareInfoJson";
    // 真实渠道
    private static final String EVENT_DATA_KEY_REAL_CHANNEL = "realChannel";

    private static final String EVENT_DATA_KEY_ENTITY_TYPE = "entityType";


    private static final String EVENT_RETRY_HANDLE_MSG_PAYMENT_TRADING_NOT_FINAL = "交易未终态";

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private IUserPayService userPayServiceImpl;

    @Autowired
    private PaymentProducer paymentProducer;
    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    /**
     * 构建 event
     *
     * @param userPaySDKResultEventInput
     * @return
     */
    public static Event buildEvent(@Valid UserPaySDKResultEventInput userPaySDKResultEventInput) {
        Event event = new Event(EventHandlerTypeEnum.USER_PAY_SDK_RESULT.name(), buildEventData(userPaySDKResultEventInput), userPaySDKResultEventInput.getOrderNo(), userPaySDKResultEventInput.getBizSerial());
        event.setNextHandleTime(DateUtils.addSeconds(new Date(), userPaySDKResultEventInput.getNextHandleTimeDelayTime()));
        event.setEventNo(userPaySDKResultEventInput.getOrderNo());
        event.setEventHandleStatus(EventHandleStatusEnum.INIT);
        return event;
    }

    @Override
    public Event buildEvent(Map<String, String> eventData, String eventNo, String bizSerial, Integer nextHandleTime) {
        return null;
    }

    @Override
    public EventHandleResult handle(Event event) throws CjjServerException {
        Args.notNull(event, "event");

        Optional<EventHandlerTypeEnum> handlerTypeEnumOptional = Enums.getIfPresent(EventHandlerTypeEnum.class, event.getEventType());
        if (!handlerTypeEnumOptional.isPresent()
                || !EventHandlerTypeEnum.USER_PAY_SDK_RESULT.equals(handlerTypeEnumOptional.get())) {
            throw new CjjServerException(ErrorRspCodeEnum.HANDLE_NOT_EXECUTE_EVENT_ERROR.getCode(), String.format(ErrorRspCodeEnum.HANDLE_NOT_EXECUTE_EVENT_ERROR.getMsg(), event.getEventType()));
        }

        if (MapUtils.isEmpty(event.getEventData())) {
            log.info(EventHandlerTypeEnum.USER_PAY_SDK_RESULT.name() + "eventData is null, eventNo={}", event.getEventNo());
            return EventHandleResult.success();
        }
        if (StringUtils.isBlank(event.getEventData().get(EVENT_DATA_KEY_PAYMENT_TRANS_ORDER_NO))) {
            log.error(EventHandlerTypeEnum.USER_PAY_SDK_RESULT.name() + "eventData orderNo is null, eventNo={}", event.getEventNo());
            throw new CjjServerException(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getCode(), String.format(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getMsg(), EVENT_DATA_KEY_PAYMENT_TRANS_ORDER_NO));
        }

        // 根据 payment_trans 中的 order_no 查询交易
        String orderNo = event.getEventData().get(EVENT_DATA_KEY_PAYMENT_TRANS_ORDER_NO);
        String entityType = event.getEventData().get(EVENT_DATA_KEY_ENTITY_TYPE);
        EntityTypeEnum entityTypeEnum = EntityTypeEnum.getByCode(entityType);

        PaymentTransInfo paymentTransInfo = mulEntityDataShardingTableService.getByOrderNo(entityTypeEnum,orderNo,TransType.USER_PAY);

        if (paymentTransInfo == null) {
            log.info(EventHandlerTypeEnum.USER_PAY_SDK_RESULT.name() + "paymentTrans is null, orderNo={}", orderNo);
            return EventHandleResult.success();
        }

//        if (PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTransInfo.getResult()))) {
//            // 终态
//            log.info(EventHandlerTypeEnum.USER_PAY_SDK_RESULT.name() + "paymentTrans is final, orderNo={}", orderNo);
//            return EventHandleResult.success();
//        }

        // 同步交易结果
        ThirdPartyChannel thirdPartyChannel = ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel());
        UserPayQueryBo userPayQueryBo = UserPayQueryBo.builder()
                .bizSerial(paymentTransInfo.getBizSerial())
                .thirdPartyChannel(thirdPartyChannel)
                .realChannel(ThirdPartyChannel.valueOf(event.getEventData().get(EVENT_DATA_KEY_REAL_CHANNEL)))
                .transInfoBo(TransInfoBo.builder().entityTypeEnum(entityTypeEnum).build())
                .build();
        UserPayQueryResultBo userPayQueryResultBo = userPayServiceImpl.resultQueryV2(userPayQueryBo);

        if (PayUtils.isFinalStatus(userPayQueryResultBo.getTransResultStatusEnum())) {
            // 终态

            // userPayQueryResultBo --> updatePaymentTransInfo
            PaymentTransInfo record = new PaymentTransInfo();
            record.setThirdPartyChannel(thirdPartyChannel.name());
            record.userPayQueryResultBo2This(userPayQueryResultBo, paymentTransInfo.fetchExtend());

            // update payment_trans 及 trans_log
            mulEntityDataShardingTableService.updateTradeResultBizSerialTransType(entityTypeEnum,TransType.USER_PAY, paymentTransInfo.getBizSerial(), record, false);
            sendSdkUserPayMessage(entityTypeEnum,paymentTransInfo.getBizSerial(), paymentTransInfo.getRealChannel());

            // 分账
            if (TransResultStatus.SUCCESS.equals(userPayQueryResultBo.getTransResultStatusEnum())) {
                // 代收成功，分账
                List<MulShareInfo> shareInfoList = Lists.newLinkedList();
                String mulShareInfoStr = event.getEventData().get(EVENT_DATA_KEY_MUL_SHARE_INFO_JSON);
                if (!StringUtils.isBlank(mulShareInfoStr)) {
                    JSONArray mulShareInfoJsonArray = JSONObject.parseArray(mulShareInfoStr);
                    shareInfoList = mulShareInfoJsonArray.toJavaList(MulShareInfo.class);
                }
                LedgerAccountInput ledgerAccountInput = LedgerAccountInput.builder()
                        .userPayBizSerial(paymentTransInfo.getBizSerial())
                        .userPayRealChannel(userPayQueryResultBo.getRealChannel())
                        .shareInfoList(shareInfoList)
                        .entityTypeEnum(entityTypeEnum)
                        .build();
                userPayServiceImpl.ledgerAccount(ledgerAccountInput);
            }

            return EventHandleResult.success();
        }
        // 非终态都重试查询
        return EventHandleResult.retry(EVENT_RETRY_HANDLE_MSG_PAYMENT_TRADING_NOT_FINAL);
    }

    /**
     * 构建 event data 参数
     *
     * @param userPaySDKResultEventInput
     * @return
     */
    private static Map<String, String> buildEventData(UserPaySDKResultEventInput userPaySDKResultEventInput) {
        HashMap<String, String> eventData = Maps.newHashMap();

        // payment_trans.order_no
        eventData.put(EVENT_DATA_KEY_PAYMENT_TRANS_ORDER_NO, userPaySDKResultEventInput.getOrderNo());
        // payment_trans.bizSerial
        eventData.put(EVENT_DATA_KEY_PAYMENT_TRANS_BIZ_SERIAL, userPaySDKResultEventInput.getBizSerial());

        eventData.put(EVENT_DATA_KEY_REAL_CHANNEL, userPaySDKResultEventInput.getRealChannel().name());

        eventData.put(EVENT_DATA_KEY_ENTITY_TYPE, userPaySDKResultEventInput.getEntityType().name());

        return eventData;
    }

    private void sendSdkUserPayMessage(EntityTypeEnum entityTypeEnum,String bizSerial, ThirdPartyChannel realChannel) {
        if (!ThirdPartyChannel.isSdkChannel(realChannel)) {
            // 支付渠道非SDK类
            return;
        }

        // 发送代收结果消息
        // PaymentTransInfo paymentTransInfoDB = paymentTransService.getByBizSerialTransType(bizSerial, TransType.USER_PAY);
        PaymentTransInfo paymentTransInfoDB = mulEntityDataShardingTableService.getByBizSerialTransType(entityTypeEnum,bizSerial, TransType.USER_PAY);
        if (!Objects.isNull(paymentTransInfoDB.getResult())
                && PayUtils.isFinalStatus(EnumUtils.getEnumIgnoreCase(TransResultStatus.class, paymentTransInfoDB.getResult()))) {
            UserPayResultMsg userPayResultMsg = buildUserPayResultMsg(paymentTransInfoDB);
            paymentProducer.sendUserPayResult(userPayResultMsg);
        }
    }

    /**
     * 代收结果消息
     *
     * @param paymentTransInfoDB
     * @return
     */
    private UserPayResultMsg buildUserPayResultMsg(PaymentTransInfo paymentTransInfoDB) {

        UserPayResultMsg userPayResultMsg = UserPayResultMsg.mappingPaymentTransInfo2This(paymentTransInfoDB);

        UserPayResultMsg.PayChannelInfo payChannelInfo = userPayResultMsg.getPayChannelInfo();
        try {
            payChannelInfo.setCode(Integer.valueOf(paymentTransInfoDB.getThirdPartyCode()));
        } catch (Exception e) {
            log.warn("Data type convert error UserPayResultMsg.code={}", paymentTransInfoDB.getThirdPartyCode(), e);
        }

        userPayResultMsg.setHbCode(paymentTransInfoDB.getHbCode());
        // 轮询渠道列表
        userPayResultMsg.setChannels(Lists.newArrayList(paymentTransInfoDB.getThirdPartyChannel()));

        // 扩展信息
        JSONObject extend = new JSONObject();
        // 代收申请时间
        extend.put(TransResultExtendKeys.TRANS_CHANNEL_APPLY_TIME, paymentTransInfoDB.getCreatedAt());
        // 代收交易完成时间
        extend.put(TransResultExtendKeys.TRANS_CHANNEL_FINAL_TIME, paymentTransInfoDB.getFinishAt());
        userPayResultMsg.setExtend(extend);

        return userPayResultMsg;
    }
}
