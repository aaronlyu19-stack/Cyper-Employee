package cn.caijiajia.payment.service.common.event.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.EventHandleResult;
import cn.caijiajia.payment.domain.bo.common.event.HisSuccessSignContractInvalidEventInput;
import cn.caijiajia.payment.domain.bo.signcontract.HisSuccessContractInvalidInput;
import cn.caijiajia.payment.service.SupportEventHandler;
import cn.caijiajia.payment.service.common.event.IEventHandler;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
import com.google.common.base.Optional;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 历史成功签约记录失效
 * 用于解决同卡同渠道无用SUCCESS协议签约记录积压问题
 */
@Slf4j
@Service
@SupportEventHandler(EventHandlerTypeEnum.HIS_SUCCESS_SIGN_CONTRACT_INVALID)
public class HisSuccessSignContractInvalidHandler implements IEventHandler {

    private static final String EVENT_DATA_KEY_INPUT_DATA = "inputData";

    @Autowired
    private ISignContractService signContractService;

    /**
     * 构建 event
     *
     * @param hisSuccessSignContractInvalidEventInput 历史签约成功记录更新为废弃状态入参
     * @return event 参数
     */
    public static Event buildEvent(@Valid HisSuccessSignContractInvalidEventInput hisSuccessSignContractInvalidEventInput) {
        String eventBizSerial = UUID.randomUUID().toString();
        Event event = new Event(EventHandlerTypeEnum.HIS_SUCCESS_SIGN_CONTRACT_INVALID.name(), buildEventData(hisSuccessSignContractInvalidEventInput), eventBizSerial, hisSuccessSignContractInvalidEventInput.getCurrentSignContractOrderNo());
        event.setEventNo(eventBizSerial);
        event.setEventHandleStatus(EventHandleStatusEnum.INIT);
        return event;
    }

    @Override
    public Event buildEvent(Map<String, String> eventData, String eventNo, String bizSerial, Integer nextHandleTime) {
        return null;
    }

    /**
     * 执行历史签约成功事件废弃任务
     *
     * @param event 事件
     * @return 执行结果
     * @throws CjjServerException 执行异常
     */
    @Override
    public EventHandleResult handle(Event event) throws CjjServerException {
        Args.notNull(event, "event");

        Optional<EventHandlerTypeEnum> handlerTypeEnumOptional = Enums.getIfPresent(EventHandlerTypeEnum.class, event.getEventType());
        if (!handlerTypeEnumOptional.isPresent()
                || !EventHandlerTypeEnum.HIS_SUCCESS_SIGN_CONTRACT_INVALID.equals(handlerTypeEnumOptional.get())) {
            throw new CjjServerException(ErrorRspCodeEnum.HANDLE_NOT_EXECUTE_EVENT_ERROR.getCode(), String.format(ErrorRspCodeEnum.HANDLE_NOT_EXECUTE_EVENT_ERROR.getMsg(), event.getEventType()));
        }
        if (MapUtils.isEmpty(event.getEventData())
                || StringUtils.isBlank(event.getEventData().get(EVENT_DATA_KEY_INPUT_DATA))) {
            log.info(EventHandlerTypeEnum.HIS_SUCCESS_SIGN_CONTRACT_INVALID.name() + "eventData is null, eventNo={}", event.getEventNo());
            throw new CjjServerException(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getCode(), String.format(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getMsg(), "event data"));
        }

        // 同步交易结果
        HisSuccessContractInvalidInput hisSuccessContractInvalidInput = buildHisSuccessContractInvalidInput(event.getEventData());
        signContractService.hisSuccessContractInvalid(hisSuccessContractInvalidInput);

        return EventHandleResult.success();
    }

    /**
     * bo转换
     * HisSuccessSignContractInvalidEventInput 2 ReContractSignInput
     *
     * @param eventData event入参
     * @return ReContractSignInput
     */
    private HisSuccessContractInvalidInput buildHisSuccessContractInvalidInput(Map<String, String> eventData) {
        String inputDataStr = eventData.get(EVENT_DATA_KEY_INPUT_DATA);
        HisSuccessSignContractInvalidEventInput addReContractTagEventInput = JSONObject.parseObject(inputDataStr, HisSuccessSignContractInvalidEventInput.class);

        return HisSuccessContractInvalidInput.builder()
                .uid(addReContractTagEventInput.getUid())
                .currentSignContractOrderNo(addReContractTagEventInput.getCurrentSignContractOrderNo())
                .cardNo(addReContractTagEventInput.getCardNo())
                .thirdPartyChannel(addReContractTagEventInput.getThirdPartyChannel())
                .build();
    }

    /**
     * 构建 event data 参数
     *
     * @param hisSuccessSignContractInvalidEventInput 历史签约成功记录更新为废弃状态入参
     * @return 业务参数
     */
    private static Map<String, String> buildEventData(HisSuccessSignContractInvalidEventInput hisSuccessSignContractInvalidEventInput) {
        HashMap<String, String> eventData = Maps.newHashMap();

        // 业务请求参数
        eventData.put(EVENT_DATA_KEY_INPUT_DATA, JSONObject.toJSONString(hisSuccessSignContractInvalidEventInput));

        return eventData;
    }

}
