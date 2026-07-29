package cn.caijiajia.payment.service.common.bizflow.silentValidateCard;

import cn.caijiajia.action.common.dto.OfferRequest;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.SilentSignConfig;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.CommonConst;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.payment.common.enums.SilentSignEventTag;
import cn.caijiajia.payment.domain.bo.common.bizflow.SilentSignKeyData;
import cn.caijiajia.payment.domain.bo.common.bizflow.SilentSignProcessBO;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.SilentSignEventParam;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IBindCardRepository;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.event.IEventHandler;
import cn.caijiajia.payment.service.common.event.IEventService;
import cn.caijiajia.payment.service.common.factory.EventHandlerFactory;
import cn.caijiajia.payment.service.common.sequence.ValidationSequenceService;
import cn.caijiajia.payment.util.BizCodeEnum;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.tradecommon.tradeutil.ObjectCheckUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.google.common.base.CaseFormat;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 累加静默签约数据，用于批次导卡签约
 *
 * @version 1.0.0
 * @date 2021/11/22
 */
@Component
@Slf4j
public class ReduceSilentSignDataProcess extends BaseBizFlowProcess<OfferRequest> {

    @Autowired
    private IEventService eventService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private IBindCardRepository bindCardRepository;

    @Autowired
    private ValidationSequenceService validationSequenceService;

    @Autowired
    private EventHandlerFactory eventHandlerFactory;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private PaymentConfigs configs;

    private static final String UNDERSCORE_SEPARATOR = "_";
    private static final String EVENT_TAG = "eventTag";
    private static final String MAX_ID = "maxId";
    private static final String REDUCE_SIGN_DATA_KEY_PREFIX = "PAYMENT:SIGN_DATA:";
    private static final String REDUCE_SILENT_SIGN_ERROR = "累加撞库数据时出现错误，bizSerial：{}";
    private static final String EVENT_NO_LIKE_VALUE = "%%\"eventNo\": \"%s\"%%";
    private static final String EVENT_TAG_LIKE_VALUE = "%\"eventTag\":\"INIT\"%";

    @Override
    protected ProcessResult doProcess(ProcessContext<OfferRequest> processContext, OfferRequest offerRequest) {
        Object flowData = processContext.getRequestParam().getFlowData();
        if (flowData instanceof SilentSignProcessBO) {
            try {
                reduceSilentData((SilentSignProcessBO) flowData);
            } catch (Exception e) {
                log.warn(REDUCE_SILENT_SIGN_ERROR, processContext.getBizSerial(), e);
                return createErrorProcessResult(e.getMessage());
            }
        }
        return createSuccessProcessResult();
    }

    private void reduceSilentData(SilentSignProcessBO silentSignProcessBO) {
        // 查询当日最新的导卡事件event
        Event latestEvent = getTodayLatestEvent(silentSignProcessBO.getMainValidationChannel().name(),
                silentSignProcessBO.getReqBody().getBankCode());
        // 当日还没有导卡事件，或者最新事件已经完成时，创建一个新导卡事件
        if (latestEvent == null || EventHandleStatusEnum.isFinished(latestEvent.getEventHandleStatus())) {
            addEvent(silentSignProcessBO, null);
            return;
        }
        String key = StringUtils.join(REDUCE_SIGN_DATA_KEY_PREFIX, latestEvent.getEventNo());
        try {
            distributedLock.lock(key);
            // 获取已生成的导卡事件，做签约数据收集操作
            Event eventFromDB = eventService.getEventWithBlobsByUniqueKeyEventNo(latestEvent.getEventNo());

            // 判断是否需要新增导卡事件，需要的新增，否则更新导卡事件，即更新当前事件已收到的最大签约记录id
            boolean needStartNewEvent = needStartNewEvent(eventFromDB, silentSignProcessBO.getBizSerial());
            if (needStartNewEvent) {
                addEvent(silentSignProcessBO, eventFromDB);
            } else {
                updateEvent(silentSignProcessBO, eventFromDB);
            }
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 新增签约事件
     * 新增事件包括初始化签约记录，如果不是当天第一个签约事件，则在此这前更新结束本次事件，即保存阶段完成
     *
     * @param processData 签约数据
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void addEvent(SilentSignProcessBO processData, Event currentEvent) {

        // 初始化签约记录
        String eventNo = null;
        if (currentEvent == null) {
            // 为了关联签约记录与事件的关系，在签约记录表payment_trans记录eventNo
            eventNo = validationSequenceService.getValidationSerialNo(BizCodeEnum.CCREPAY.name().toLowerCase());
            processData.setEventNo(eventNo);
        }else{
            processData.setEventNo(currentEvent.getEventNo());
        }
        Long id = initSignContractPaymentTrans(processData);

        if (currentEvent != null) {
            // 更新事件登记的最新签约记录id
            currentEvent.getEventData().put(MAX_ID, Objects.toString(id));
            currentEvent.getEventData().put(EVENT_TAG, SilentSignEventTag.STORED_SIGN_DATA.name());
            eventService.updateByPrimaryKeySelective(currentEvent.getId(), currentEvent);
            return;
        }

        // 构造新事件并保存
        SilentSignEventParam eventParam = new SilentSignEventParam();
        eventParam.setBatchCode(processData.getBatchCode());
        eventParam.setMerchId(processData.getReqBody().getMerchantId());
        eventParam.setEventTag(SilentSignEventTag.INIT);
        eventParam.setMinId(id);
        eventParam.setMaxId(id);
        SilentSignConfig silentSignConfig = configs.getValidationChannelSilentSignConfig().get(processData.getMainValidationChannel().name());
        int expectedSignAmount =
                Optional.ofNullable(silentSignConfig).map(SilentSignConfig::getExpectedSignCount).orElse(20);
        eventParam.setExpectCount(expectedSignAmount);

        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String bankCode = processData.getReqBody().getBankCode();
        Long fileNo = validationSequenceService.getBatchSilentFileNo();
        eventParam.setFileName(StringUtils.joinWith(UNDERSCORE_SEPARATOR, date, bankCode, fileNo));

        int nextHandleTime = Optional.ofNullable(silentSignConfig).map(SilentSignConfig::getEventStartTime).orElse(0);
        String eventType = configs.getValidationChannelSilentSignConfig().get(processData.getMainValidationChannel().name()).getBatchSignEventType();
        // 获取 handler 实现
        IEventHandler handler = eventHandlerFactory.getEventHandler(EnumUtils.getEnum(EventHandlerTypeEnum.class, eventType));
        Map<String, String> eventData = JSON.parseObject(JSON.toJSONString(eventParam), new TypeReference<Map<String, String>>() {
        });
        Event nextEvent = handler.buildEvent(eventData, eventNo, processData.getBizSerial(), nextHandleTime);
        nextEvent.setHandleType(processData.getReqBody().getBankCode());
        eventService.insertEvent(nextEvent, CommonConst.PAYMENT_SYSTEM_NAME);

    }

    /**
     * 更新签约事件
     *
     * @param processData 签约数据
     * @param event       签约事件
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void updateEvent(SilentSignProcessBO processData, Event event) {
        // 初始化签约记录
        processData.setEventNo(event.getEventNo());
        Long id = initSignContractPaymentTrans(processData);

        // 更新事件登记的最新签约记录id
        event.getEventData().put(MAX_ID, Objects.toString(id));
        eventService.updateByPrimaryKeySelective(event.getId(), event);
    }

    /**
     * 申请协议绑卡时初始化记录
     *
     * @param processData 流程数据
     * @return 初始化的数据
     */
    private Long initSignContractPaymentTrans(SilentSignProcessBO processData) {
        SilentSignKeyData signKeyData = processData.getReqBody();
        CardValidationRequestForm cardValidationRequestForm = new CardValidationRequestForm();
        cardValidationRequestForm.setBizSerial(processData.getBizSerial());
        cardValidationRequestForm.setTransSerial(signKeyData.getOrderNo());
        cardValidationRequestForm.setMerchSerial(validationSequenceService.getValidationSerialNo(BizCodeEnum.CCREPAY.name().toLowerCase()));
        cardValidationRequestForm.setUid(processData.getUid());
        cardValidationRequestForm.setBizCode(BizCodeEnum.CCREPAY.name());
        cardValidationRequestForm.setName(signKeyData.getName());
        cardValidationRequestForm.setMobile(signKeyData.getMobile());
        cardValidationRequestForm.setCertificateType(EnumUtils.getEnum(CertificateType.class,
                signKeyData.getCertificateType()));
        cardValidationRequestForm.setCertificateNo(signKeyData.getCertificateNo());
        cardValidationRequestForm.setCardType(EnumUtils.getEnum(CardTypeEnum.class, signKeyData.getCardType()));
        cardValidationRequestForm.setCardNo(signKeyData.getCardNo());
        cardValidationRequestForm.setBankName(signKeyData.getBankName());
        cardValidationRequestForm.setMerchId(signKeyData.getMerchantId());
        cardValidationRequestForm.setRequestFlag(EventHandlerTypeEnum.YEEPAY_BATCH_SILENT_SIGN.name());
        cardValidationRequestForm.setEventNo(processData.getEventNo());

        String thirdPartyChannel = processData.getMainValidationChannel().name();
        String channelList = processData.getSecondaryValidationChannel().name();
        return bindCardRepository.initSignContract(cardValidationRequestForm, thirdPartyChannel, channelList);
    }

    /**
     * 是否需要启动新的事件
     * 当前事件关联的交易订单范围已大于或等于期望签约数量，则启动新事件，反之，则继续追加
     * 以下情况属于异常情况，将中断当前业务流：
     * 1.最新事件不存在，说明是当天第一个事件，刚初始化且已经结束，不应该进当前逻辑；
     * 2.最新事件没有事件数据；
     * 3.最新事件没有记录最大、最小交易记录id
     *
     * @param latestEvent 最新事件
     * @param bizSerial   业务流水号
     * @return 是否需要启动新事件
     */
    private boolean needStartNewEvent(Event latestEvent, String bizSerial) {
        ObjectCheckUtils.requireNotNull(latestEvent, ErrorRspCodeEnum.EVENT_NOT_FOUND_ERROR, bizSerial);
        Map<String, String> eventData = latestEvent.getEventData();
        ObjectCheckUtils.requireNotNull(latestEvent, ErrorRspCodeEnum.EVENT_DATA_ERROR, latestEvent.getEventNo());
        SilentSignEventParam eventParam = JSON.parseObject(JSON.toJSONString(eventData), SilentSignEventParam.class);
        ObjectCheckUtils.requireNotNull(eventParam, ErrorRspCodeEnum.EVENT_DATA_ERROR, latestEvent.getEventNo());
        ObjectCheckUtils.requireNotNull(eventParam.getMinId(), ErrorRspCodeEnum.EVENT_DATA_ERROR, latestEvent.getEventNo());
        ObjectCheckUtils.requireNotNull(eventParam.getMaxId(), ErrorRspCodeEnum.EVENT_DATA_ERROR, latestEvent.getEventNo());
        List<PaymentTransInfo> paymentTransInfoList =
                paymentTransRepository.getPaymentTransInfoList(TransType.SIGN_CONTRACT, eventParam.getMinId(),
                        eventParam.getMaxId(), String.format(EVENT_NO_LIKE_VALUE, latestEvent.getEventNo()));
        if (CollectionUtils.isNotEmpty(paymentTransInfoList)
                && paymentTransInfoList.size() >= eventParam.getExpectCount() - 1) {
            return true;
        }
        return false;
    }


    /**
     * 获取当日最新的导卡事件
     *
     * @param validationChannel 验卡渠道
     * @return 当前渠道当日最新的导卡事件
     */
    private Event getTodayLatestEvent(String validationChannel, String bankCode) {
        Pair<Date, Date> todayDatePair = getTodayMinAndMaxDate();
        String batchSignEventType = configs.getValidationChannelSilentSignConfig().get(validationChannel).getBatchSignEventType();
        return eventService.getLatestEvent(todayDatePair.getLeft(), todayDatePair.getRight(),
                Lists.newArrayList(EventHandleStatusEnum.INIT.name()), batchSignEventType, bankCode, EVENT_TAG_LIKE_VALUE);
    }

    /**
     * 获得当天最小/最大时间
     *
     * @return 获得当天最小/最大时间 left:最小时间 right:最大时间
     */
    private Pair<Date, Date> getTodayMinAndMaxDate() {
        LocalDateTime localDateTime = LocalDateTime.now();
        LocalDateTime startOfDay = localDateTime.with(LocalTime.MIN);
        Date startDate = Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime endOfDay = localDateTime.with(LocalTime.MAX);
        Date endDate = Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
        return Pair.of(startDate, endDate);
    }

    @Override
    public String getName() {
        return CaseFormat.UPPER_CAMEL.converterTo(CaseFormat.LOWER_CAMEL).convert(this.getClass().getSimpleName());
    }
}
