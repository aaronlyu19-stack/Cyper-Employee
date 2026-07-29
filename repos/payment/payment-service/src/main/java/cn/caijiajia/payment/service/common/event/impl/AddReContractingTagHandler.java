package cn.caijiajia.payment.service.common.event.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.payment.domain.bo.common.event.AddReContractTagEventInput;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.EventHandleResult;
import cn.caijiajia.payment.domain.bo.signcontract.ReContractSignInput;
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
import org.apache.commons.lang3.time.DateUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.validation.Valid;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 协议签约记录重新签约打标
 */
@Slf4j
@Service
@SupportEventHandler(EventHandlerTypeEnum.ADD_RE_CONTRACTING_TAG)
public class AddReContractingTagHandler implements IEventHandler {

    private static final String EVENT_DATA_KEY_INPUT_DATA = "inputData";

    @Autowired
    private ISignContractService signContractService;

    /**
     * 构建 event
     *
     * @param addReContractingTagEventInput 添加重新签约标记入参
     * @return event 参数
     */
    public static Event buildEvent(@Valid AddReContractTagEventInput addReContractingTagEventInput) {
        String eventBizSerial = addReContractingTagEventInput.getEventNo();
        if (StringUtils.isBlank(eventBizSerial)) {
            eventBizSerial = buildEventBizSerial(addReContractingTagEventInput);
        }
        Event event = new Event(EventHandlerTypeEnum.ADD_RE_CONTRACTING_TAG.name(), buildEventData(addReContractingTagEventInput), eventBizSerial, addReContractingTagEventInput.getSignContractOrderNo());
        int nextHandleTimeDelayTime = addReContractingTagEventInput.getNextHandleTimeDelayTime() == null ? 1 : addReContractingTagEventInput.getNextHandleTimeDelayTime();
        event.setNextHandleTime(DateUtils.addSeconds(new Date(), nextHandleTimeDelayTime));
        event.setEventNo(eventBizSerial);
        event.setEventHandleStatus(EventHandleStatusEnum.INIT);
        return event;
    }

    @Override
    public Event buildEvent(Map<String, String> eventData, String eventNo, String bizSerial, Integer nextHandleTime) {
        return null;
    }

    /**
     * 执行添加重新签约打标任务
     *
     * @param event 事件
     * @return 执行结果
     * @throws CjjServerException 处理异常
     */
    @Override
    public EventHandleResult handle(Event event) throws CjjServerException {
        Args.notNull(event, "event");

        Optional<EventHandlerTypeEnum> handlerTypeEnumOptional = Enums.getIfPresent(EventHandlerTypeEnum.class, event.getEventType());
        if (!handlerTypeEnumOptional.isPresent()
                || !EventHandlerTypeEnum.ADD_RE_CONTRACTING_TAG.equals(handlerTypeEnumOptional.get())) {
            throw new CjjServerException(ErrorRspCodeEnum.HANDLE_NOT_EXECUTE_EVENT_ERROR.getCode(), String.format(ErrorRspCodeEnum.HANDLE_NOT_EXECUTE_EVENT_ERROR.getMsg(), event.getEventType()));
        }
        if (MapUtils.isEmpty(event.getEventData())
                || StringUtils.isBlank(event.getEventData().get(EVENT_DATA_KEY_INPUT_DATA))) {
            log.info(EventHandlerTypeEnum.ADD_RE_CONTRACTING_TAG.name() + "eventData is null, eventNo={}", event.getEventNo());
            throw new CjjServerException(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getCode(), String.format(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getMsg(), "event data"));
        }

        // 同步交易结果
        ReContractSignInput reContractSignInput = buildReContractSignInput(event.getEventData());
        signContractService.addReContractSignFlag(reContractSignInput);

        return EventHandleResult.success();
    }

    /**
     * bo转换
     * AddReContractTagEventInput 2 ReContractSignInput
     *
     * @param eventData event入参
     * @return ReContractSignInput
     */
    private ReContractSignInput buildReContractSignInput(Map<String, String> eventData) {
        String inputDataStr = eventData.get(EVENT_DATA_KEY_INPUT_DATA);
        AddReContractTagEventInput addReContractTagEventInput = JSONObject.parseObject(inputDataStr, AddReContractTagEventInput.class);

        return ReContractSignInput.builder()
                .uid(addReContractTagEventInput.getUid())
                .userPayBizSerial(addReContractTagEventInput.getUserPayBizSerial())
                .userPayFailMessage(addReContractTagEventInput.getUserPayFailMessage())
                .signContractOrderNo(addReContractTagEventInput.getSignContractOrderNo())
                .thirdPartyChannel(addReContractTagEventInput.getThirdPartyChannel())
                .build();
    }

    /**
     * 构建 event data 参数
     *
     * @param addReContractingTagEventInput 添加重新签约标记入参
     * @return 请求业务参数
     */
    private static Map<String, String> buildEventData(AddReContractTagEventInput addReContractingTagEventInput) {
        HashMap<String, String> eventData = Maps.newHashMap();

        // 业务请求参数
        eventData.put(EVENT_DATA_KEY_INPUT_DATA, JSONObject.toJSONString(addReContractingTagEventInput));

        return eventData;
    }

    /**
     * 构建event 流水号
     *
     * @param addReContractingTagEventInput 添加重新签约标记
     * @return 流水号
     */
    public static String buildEventBizSerial(AddReContractTagEventInput addReContractingTagEventInput) {
        String uid = addReContractingTagEventInput.getUid();
        String thirdPartyChannel = addReContractingTagEventInput.getThirdPartyChannel();

        return StringUtils.join("SC", "_", thirdPartyChannel, "_", uid);
    }

}
