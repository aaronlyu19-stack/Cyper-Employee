package cn.caijiajia.payment.service.common.event.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.event.SignContractSyncResultEventInput;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.EventHandleResult;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractResultInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractResultBo;
import cn.caijiajia.payment.service.SupportEventHandler;
import cn.caijiajia.payment.service.common.event.IEventHandler;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.util.PayUtils;
import com.google.common.base.Enums;
import com.google.common.base.Optional;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.Valid;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付宝协议签约结果同步
 *
 * @date 2021-09-15 18:24
 */
@Slf4j
@Service
@SupportEventHandler(EventHandlerTypeEnum.SIGN_CONTRACT_SYNC_RESULT)
public class SignContractSyncResultHandler implements IEventHandler {

    private static final String EVENT_DATA_KEY_PAYMENT_TRANS_ORDER_NO = "paymentTransOrderNo";
    private static final String EVENT_DATA_KEY_THIRD_PARTY_CHANNEL = "thirdPartyChannel";

    private static final String EVENT_RETRY_HANDLE_MSG_PAYMENT_TRADING_NOT_FINAL = "交易未终态";

    @Autowired
    private ISignContractService signContractService;

    /**
     * 构建 event
     *
     * @param signContractSyncResultEventInput
     * @return
     */
    public static Event buildEvent(@Valid SignContractSyncResultEventInput signContractSyncResultEventInput) {
        Event event = new Event(EventHandlerTypeEnum.SIGN_CONTRACT_SYNC_RESULT.name(), buildEventData(signContractSyncResultEventInput), signContractSyncResultEventInput.getOrderNo(), signContractSyncResultEventInput.getOrderNo());
        event.setNextHandleTime(DateUtils.addSeconds(new Date(), signContractSyncResultEventInput.getNextHandleTimeDelayTime()));
        event.setEventNo(signContractSyncResultEventInput.getOrderNo());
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
                || !EventHandlerTypeEnum.SIGN_CONTRACT_SYNC_RESULT.equals(handlerTypeEnumOptional.get())) {
            throw new CjjServerException(ErrorRspCodeEnum.HANDLE_NOT_EXECUTE_EVENT_ERROR.getCode(), String.format(ErrorRspCodeEnum.HANDLE_NOT_EXECUTE_EVENT_ERROR.getMsg(), event.getEventType()));
        }
        if (MapUtils.isEmpty(event.getEventData())) {
            log.info(EventHandlerTypeEnum.SIGN_CONTRACT_SYNC_RESULT.name() + "eventData is null, eventNo={}", event.getEventNo());
            throw new CjjServerException(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getCode(), String.format(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getMsg(), "event data"));
        }
        String orderNo = event.getEventData().get(EVENT_DATA_KEY_PAYMENT_TRANS_ORDER_NO);
        String thirdPartyChannel = event.getEventData().get(EVENT_DATA_KEY_THIRD_PARTY_CHANNEL);
        if (StringUtils.isBlank(orderNo)
                || StringUtils.isBlank(thirdPartyChannel)) {
            log.error(EventHandlerTypeEnum.SIGN_CONTRACT_SYNC_RESULT.name() + "eventData orderNo or thirdPartyChannel is null, eventNo={}", event.getEventNo());
            throw new CjjServerException(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getCode(), String.format(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getMsg(), EVENT_DATA_KEY_PAYMENT_TRANS_ORDER_NO));
        }

        // 同步交易结果
        QuerySignContractResultInput querySignContractResultInput = QuerySignContractResultInput.builder()
                .thirdPartyChannel(ThirdPartyChannel.valueOf(thirdPartyChannel))
                .orderNo(orderNo)
                .build();
        SignContractResultBo signContractResultBo = signContractService.resultQuery(querySignContractResultInput);

        if (PayUtils.isFinalStatus(signContractResultBo.getTransResultStatusEnum())) {
            // 终态
            return EventHandleResult.success();
        }
        if (TransResultStatus.NOT_FOUND.equals(signContractResultBo.getTransResultStatusEnum())) {
            // payment_trans 记录不存在
            return EventHandleResult.success();
        }
        // 非终态都重试查询
        return EventHandleResult.retry(EVENT_RETRY_HANDLE_MSG_PAYMENT_TRADING_NOT_FINAL);
    }

    /**
     * 构建 event data 参数
     *
     * @param signContractSyncResultEventInput
     * @return
     */
    private static Map<String, String> buildEventData(SignContractSyncResultEventInput signContractSyncResultEventInput) {
        HashMap<String, String> eventData = Maps.newHashMap();

        // payment_trans.order_no
        eventData.put(EVENT_DATA_KEY_PAYMENT_TRANS_ORDER_NO, signContractSyncResultEventInput.getOrderNo());
        // 支付渠道
        eventData.put(EVENT_DATA_KEY_THIRD_PARTY_CHANNEL, signContractSyncResultEventInput.getThirdPartyChannelEnum().name());

        return eventData;
    }

}
