package cn.caijiajia.payment.service.common.event.impl;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.filegw.IBindCardFileGwClient;
import cn.caijiajia.payment.client.wrapper.filegw.BindCardDownloadDataRequest;
import cn.caijiajia.payment.client.wrapper.filegw.BindCardDownloadDataResponse;
import cn.caijiajia.payment.client.wrapper.filegw.BindCardUploadDataRequest;
import cn.caijiajia.payment.client.wrapper.filegw.BindCardUploadDataResponse;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.SilentSignConfig;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.DictCodeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.BizResponseCodeEnum;
import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.payment.common.enums.SilentSignEventTag;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.EventHandleResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IBindCardRepository;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.SupportEventHandler;
import cn.caijiajia.payment.service.common.IDictService;
import cn.caijiajia.payment.service.common.event.IEventHandler;
import cn.caijiajia.payment.service.common.event.IEventService;
import cn.caijiajia.payment.util.MessageFormatterUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.math.NumberUtils;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 易宝导卡撞库事件处理
 *
 * @version 1.0.0
 * @date 2021/11/25
 */
@Component
@Slf4j
@SupportEventHandler(EventHandlerTypeEnum.YEEPAY_BATCH_SILENT_SIGN)
public class YeePayBatchSilentSignHandler implements IEventHandler {

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private IBindCardRepository bindCardRepository;

    @Autowired
    private IEventService eventService;

    @Autowired
    private OssService ossService;

    @Autowired
    private IDictService dictService;

    @Autowired
    private IBindCardFileGwClient bindCardFileGwClient;

    @Value("${payment.signcontract.oss.bucketname}")
    private String signContractOssBucketName;

    @Autowired
    private PaymentConfigs configs;

    private static final String SIGN_CONTRACT_OSS_FOLDER = "batch-silent/yeepay/";


    // 导卡请求文件头
    private static final ArrayList<String> SIGN_CARD_REQ_CSV_FIELD_TITLE_LIST = Lists.newArrayList("merchantNo",
            "identityId", "identityType", "cardNo", "idCardNo", "userName", "phone");
    // 导卡请求文件字段名
    private static final ArrayList<String> SIGN_CARD_REQ_CSV_FIELD_VALUE_LIST = Lists.newArrayList("thirdPartyMerchId",
            "orderNo", "certificateType", "cardNo", "certificateNo", "name", "mobile");

    // 导卡响应文件头
    private static final ArrayList<String> SIGN_CARD_RES_CSV_FIELD_LIST = Lists.newArrayList("rawNo", "merchantNo",
            "identityId", "identityType", "cardNo", "status", "errCode", "errMsg", "realBankCode");
    // 导卡响应文件字段
    private static final int SIGN_CARD_RES_CSV_FIELD_NUM = 9;
    private static final Map<String, Integer> SIGN_CARD_RES_CSV_FIELD_MAP = Maps.newHashMap();
    private static final String IDENTITY_ID = "identityId";
    private static final String STATUS = "status";
    private static final String ERR_CODE = "errCode";
    private static final String ERR_MSG = "errMsg";

    // csv分隔符
    private static final String CSV_SEPARATOR = ",";
    private static final String LINE_SEPARATOR = "line.separator";

    // 压缩的签约文件临时保存目录
    private static final String SIGN_REQ_OSS_FILE_SUFFIX = "request.csv";
    private static final String SIGN_RES_OSS_FILE_SUFFIX = "response.csv";
    private static final String DATE_TIME_FORMAT = "yyyyMMddHHmmss";
    private static final String UNDERSCORE_SEPARATOR = "_";
    private static final String ADDRESS_SEPARATOR = "/";

    // 导卡事件的event_data_json_str相关的key
    private static final String EVENT_TAG = "eventTag";
    private static final String PAYMENT_TRANS_MIN_ID = "minId";
    private static final String PAYMENT_TRANS_MAX_ID = "maxId";
    private static final String SIGN_FILE_NAME = "fileName";
    private static final String SIGN_REQ_FILE_PATH = "reqFilePath";
    private static final String SIGN_RES_FILE_PATH = "resFilePath";
    private static final String MERCH_ID = "merchId";
    private static final String BATCH_CODE = "batchCode";
    private static final String ACTUAL_COUNT = "actualCount";

    //导卡事件处理的错误描述
    private static final String NOT_FOUND_PAYMENT_TRANS = "没有找到应该要签约的记录，eventNo:{}。";
    private static final String BUILD_SIGN_CARD_REQ_ERROR = "构建签约数据发生异常，orderNo:{},field:{}。";
    private static final String EVENT_TAG_STATUS_ERROR = "当前事件状态不能处理";
    private static final String UPLOAD_SIGN_FILE_ERROR = "上传签约文件失败，fileName:{}。";
    private static final String PARSE_SIGN_RESULT_STREAM_ERROR = "解析下载的签约结果流发生异常，eventNo:{}。";
    private static final String DOWNLOAD_SIGN_RESULT_RES_ERROR = "未能从文件网关下载到签约结果";
    private static final String DOWNLOAD_SIGN_RESULT_FILE_ERROR = "未能从OSS桶下载到签约结果";
    private static final String READ_SIGN_RESULT_FILE_IO_ERROR = "从签约结果文件流读取内容时异常，eventNo:{}";
    private static final String READ_SIGN_RESULT_FILE_ERROR = "未能从签约结果文件流读取到内容";
    private static final String SIGN_RESULT_HEAD_LINE_ERROR = "签约结果无效，标题行和约定不一致";
    private static final String SIGN_RESULT_COUNT_ERROR = "签约结果条数小于请求签约条数";
    private static final String UPDATE_RESULT_COUNT_ERROR = "更新签约结果条数小于签约结果条数";
    private static final String SIGN_TRANS_NOT_FOUND = "签约结果对应的签约记录找不到";
    private static final String UPDATE_PAYMENT_TRANS_ERROR = "更新签约记录发生异常，orderNo:{}";
    private static final String HANDLE_STAGE_TAG_LOG = "撞库已完成阶段:{}，eventNo:{}";
    private static final String BATCH_CODE_LIKE_VALUE = "%%\"batchCode\":\"%s\"%%";
    private static final String EVENT_NO_LIKE_VALUE = "%%\"eventNo\": \"%s\"%%";

    private static final Map<String, String> STATUS_MAP = Maps.newHashMap();

    static {
        STATUS_MAP.put("SIGN_FAIL", TransResultStatus.FAILED.name());
        STATUS_MAP.put("SIGN_SUCCESS", TransResultStatus.SUCCESS.name());
        SIGN_CARD_RES_CSV_FIELD_MAP.put(IDENTITY_ID, 2);
        SIGN_CARD_RES_CSV_FIELD_MAP.put(STATUS, 5);
        SIGN_CARD_RES_CSV_FIELD_MAP.put(ERR_CODE, 6);
        SIGN_CARD_RES_CSV_FIELD_MAP.put(ERR_MSG, 7);
    }

    @Override
    public Event buildEvent(Map<String, String> eventData, String eventNo, String bizSerial, Integer nextHandleTime) {
        Event event = new Event(EventHandlerTypeEnum.YEEPAY_BATCH_SILENT_SIGN.name(), eventData,
                bizSerial, bizSerial);
        if (nextHandleTime != null) {
            event.setNextHandleTime(DateUtils.addMinutes(new Date(), nextHandleTime));
        }
        event.setEventNo(eventNo);
        event.setEventHandleStatus(EventHandleStatusEnum.INIT);
        return event;
    }

    @Override
    public EventHandleResult handle(Event event) throws CjjServerException {
        Args.notNull(event, "event");
        Map<String, String> eventData = event.getEventData();
        Args.notNull(eventData, "eventData");

        // 如果当前经营活动引擎任务已处理完成，可以把撞库阶段状态标记为 STORED_SIGN_DATA
        String batchCode = eventData.get(BATCH_CODE);
        if (SilentSignEventTag.INIT.name().equals(getEventTag(event)) && isFinishedBizPlan(ValidationChannel.YEEPAY.name(), batchCode,
                event.getCreateAt())) {
            handleTrailingSignData(event);
        }

        if (SilentSignEventTag.INIT.name().equals(getEventTag(event))) {
            return EventHandleResult.retry(EVENT_TAG_STATUS_ERROR);
        }

        // 如果当前撞库事件“签约数据已保存到DB”，可以继续生成签约文件，为请求渠道方做基础条件
        if (SilentSignEventTag.STORED_SIGN_DATA.name().equals(getEventTag(event))) {
            log.info(HANDLE_STAGE_TAG_LOG, SilentSignEventTag.STORED_SIGN_DATA.getDesc(), event.getEventNo());
            // 查询事件已保存处理的签约记录
            long minId = NumberUtils.toLong(eventData.get(PAYMENT_TRANS_MIN_ID));
            long maxId = NumberUtils.toLong(eventData.get(PAYMENT_TRANS_MAX_ID));
            List<PaymentTransInfo> paymentTransInfoList =
                    paymentTransRepository.getPaymentTransInfoList(TransType.SIGN_CONTRACT,minId,
                    maxId,String.format(EVENT_NO_LIKE_VALUE,event.getEventNo()));
            if (CollectionUtils.isEmpty(paymentTransInfoList)) {
                log.warn(NOT_FOUND_PAYMENT_TRANS, event.getEventNo());
                return EventHandleResult.fail(MessageFormatterUtil.format(NOT_FOUND_PAYMENT_TRANS, event.getEventNo()));
            }

            eventData.put(ACTUAL_COUNT, String.valueOf(paymentTransInfoList.size()));

            // 生成并归档签约文件
            try {
                generateAndArchiveSignFile(paymentTransInfoList, event);
            } catch (Exception e) {
                return EventHandleResult.retry(e.getMessage());
            }
        }

        //  如果当前撞库事件的签约数据“签约文件已生成”，可将签约文件提交给渠道方处理
        if (SilentSignEventTag.GENERATED_SIGN_FILE.name().equals(getEventTag(event))) {
            log.info(HANDLE_STAGE_TAG_LOG, SilentSignEventTag.GENERATED_SIGN_FILE.getDesc(), event.getEventNo());
            try {
                submitSignData2Channel(event);
            } catch (Exception e) {
                return EventHandleResult.retry(e.getMessage());
            }
        }

        // 如果当前撞库事件的签约数据“已提交签约文件至渠道方”，可进入下载签约结果阶段
        List<String> signResultList = null;
        if (SilentSignEventTag.UPLOADED_SIGN_FILE.name().equals(getEventTag(event))) {
            log.info(HANDLE_STAGE_TAG_LOG, SilentSignEventTag.UPLOADED_SIGN_FILE.getDesc(), event.getEventNo());
            try {
                signResultList = downloadSignResultFromFileGW(event);
            } catch (Exception e) {
                return EventHandleResult.retry(e.getMessage());
            }
        }

        // 如果当前撞库事件“已从渠道方下载签约文件”，可进行解析并更新签约结果
        if (SilentSignEventTag.DOWNLOADED_SIGN_FILE.name().equals(getEventTag(event))) {
            log.info(HANDLE_STAGE_TAG_LOG, SilentSignEventTag.DOWNLOADED_SIGN_FILE.getDesc(), event.getEventNo());
            // 解析结果前因为停服等原因，已获取到的文件流丢失，则重新获取文件流
            if (CollectionUtils.isEmpty(signResultList)) {
                signResultList = downloadSignResultFromOSS(event);
            }

            try {
                // 解析并更新签约结果到DB
                parseAndUpdateSignResult(event, signResultList);
                log.info(HANDLE_STAGE_TAG_LOG, SilentSignEventTag.UPDATED_SIGN_RESULT.getDesc(), event.getEventNo());
                return EventHandleResult.success();
            } catch (Exception e) {
                log.warn(PARSE_SIGN_RESULT_STREAM_ERROR, event.getEventNo());
                return EventHandleResult.retry(e.getMessage());
            }
        }

        return EventHandleResult.fail(EVENT_TAG_STATUS_ERROR);
    }

    /**
     * 获取事件的处理阶段标记
     *
     * @param event 撞库事件
     * @return 阶段标记
     */
    private String getEventTag(Event event) {
        Map<String, String> eventData = event.getEventData();
        return eventData.get(EVENT_TAG);
    }

    /**
     * 判断当前的活动引擎任务是否完成
     *
     * @param channel   验卡渠道
     * @param batchCode 批次号
     * @param createdAt 事件的创建时间
     * @return 是否完成
     */
    private boolean isFinishedBizPlan(String channel, String batchCode, Date createdAt) {
        Instant instant = createdAt.toInstant();
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, zone);
        LocalDateTime startOfDay = localDateTime.with(LocalTime.MIN);
        Date startDate = Date.from(startOfDay.atZone(zone).toInstant());
        String extendLikeValue = null;
        if (StringUtils.isNotBlank(batchCode)) {
            extendLikeValue = String.format(BATCH_CODE_LIKE_VALUE, batchCode);
        }
        Event firstEvent = eventService.getFirstEvent(EventHandlerTypeEnum.YEEPAY_BATCH_SILENT_SIGN.name(), startDate, extendLikeValue);
        Map<String, SilentSignConfig> silentSignConfig = configs.getValidationChannelSilentSignConfig();
        if (firstEvent != null && MapUtils.isNotEmpty(silentSignConfig) && silentSignConfig.get(channel) != null) {
            return silentSignConfig.get(channel).isFinishedBizPlan(firstEvent.getCreateAt());
        }
        return false;
    }

    /**
     * 处理活动引擎任务最后进来的签约记录
     *
     * @param event 撞库事件
     */
    private void handleTrailingSignData(Event event) {
        Map<String, String> eventData = event.getEventData();
        eventData.put(EVENT_TAG, SilentSignEventTag.STORED_SIGN_DATA.name());
        eventService.updateByPrimaryKeySelective(event.getId(), event);
    }

    /**
     * 生成签约文件的内容
     *
     * @param paymentTransInfoList 签约记录列表
     * @return 签约文件内容
     */
    private String buildSignFileContent(List<PaymentTransInfo> paymentTransInfoList) {
        if (CollectionUtils.isEmpty(paymentTransInfoList)) {
            return null;
        }
        StringBuilder signFileContent = new StringBuilder();
        for (String title : SIGN_CARD_REQ_CSV_FIELD_TITLE_LIST) {
            signFileContent.append(title).append(CSV_SEPARATOR);
        }
        signFileContent.append(System.getProperty(LINE_SEPARATOR));
        for (PaymentTransInfo paymentTransInfo : paymentTransInfoList) {
            for (String field : SIGN_CARD_REQ_CSV_FIELD_VALUE_LIST) {
                try {
                    signFileContent.append(FieldUtils.readField(paymentTransInfo, field, true)).append(CSV_SEPARATOR);
                } catch (IllegalAccessException e) {
                    log.warn(BUILD_SIGN_CARD_REQ_ERROR, paymentTransInfo.getOrderNo(), field, e);
                    throw new CjjServerException(ErrorRspCodeEnum.BUILD_FILE_DATA_ERROR.getCode(),
                            ErrorRspCodeEnum.BUILD_FILE_DATA_ERROR.getMsg());
                }
            }

            if (TransResultStatus.INIT.name().equals(paymentTransInfo.getResult())) {
                paymentTransInfo.setResult(TransResultStatus.UNKNOWN.name());
                try {
                    bindCardRepository.updateSignContract(paymentTransInfo, TransResultStatus.INIT);
                } catch (Exception e) {
                    log.warn(UPDATE_PAYMENT_TRANS_ERROR, paymentTransInfo.getOrderNo(), e);
                    throw new CjjServerException(ErrorRspCodeEnum.UPDATE_DB_DATA_ERROR.getCode(),
                            ErrorRspCodeEnum.UPDATE_DB_DATA_ERROR.getMsg());
                }
            }
            signFileContent.append(System.getProperty(LINE_SEPARATOR));
        }
        return signFileContent.toString();
    }

    /**
     * 生成签约文件并归档
     *
     * @param paymentTransInfoList 签约记录列表
     * @param event                撞库事件
     */
    private void generateAndArchiveSignFile(List<PaymentTransInfo> paymentTransInfoList, Event event) {
        Map<String, String> eventData = event.getEventData();
        String signFileName = eventData.get(SIGN_FILE_NAME);
        // 生成签约文件内容
        String signFileContent = buildSignFileContent(paymentTransInfoList);
        if (StringUtils.isBlank(signFileContent)) {
            return;
        }

        // 归档提交的签约文件
        String signRequestOssFilePath = getArchivedFileOSSPath(signFileName, SIGN_REQ_OSS_FILE_SUFFIX);
        boolean uploadResult = saveFile2OSS(signFileContent, signRequestOssFilePath);
        if (!uploadResult) {
            return;
        }

        // 更新事件阶段状态
        eventData.put(SIGN_REQ_FILE_PATH, signRequestOssFilePath);
        eventData.put(EVENT_TAG, SilentSignEventTag.GENERATED_SIGN_FILE.name());
        eventService.updateByPrimaryKeySelective(event.getId(), event);
    }

    /**
     * 保存文件到oss
     *
     * @param fileContent 文件内容
     * @param keyName     文件保存的路径key
     * @return 是否保存成功
     */
    private boolean saveFile2OSS(String fileContent, String keyName) {
        if (StringUtils.isAnyBlank(fileContent, keyName)) {
            return false;
        }
        InputStream inputStream = new ByteArrayInputStream(fileContent.getBytes());
        return saveFile2OSS(inputStream, keyName);
    }

    /**
     * 保存文件到oss
     *
     * @param inputStream 文件流
     * @param keyName     文件保存的路径key
     * @return 是否保存成功
     */
    private boolean saveFile2OSS(InputStream inputStream, String keyName) {
        if (inputStream == null || StringUtils.isBlank(keyName)) {
            return false;
        }
        try {
            return ossService.uploadFile(signContractOssBucketName, keyName, inputStream, MediaType.APPLICATION_OCTET_STREAM_VALUE);
        } catch (Exception e) {
            log.warn(UPLOAD_SIGN_FILE_ERROR, keyName, e);
            throw new CjjServerException(ErrorRspCodeEnum.UPLOAD_DATA_2_OSS.getCode(),
                    ErrorRspCodeEnum.UPLOAD_DATA_2_OSS.getMsg());
        }

    }

    /**
     * 提交签约文件到渠道方
     *
     * @param signFilePath 签约文件路径
     * @param signFileName 签约文件名
     * @param merchId      商户号
     */
    private void submitSignFile(String signFilePath, String signFileName, String merchId) {
        BindCardUploadDataRequest bindCardUploadDataRequest = new BindCardUploadDataRequest();
        bindCardUploadDataRequest.setBizTypeEnumV2(BizTypeEnumV2.UPLOAD_SIGN_FILE);
        bindCardUploadDataRequest.setThirdPartyChannel(ThirdPartyChannel.YEECONTRACTPAY);
        bindCardUploadDataRequest.setSrcFilePathId(signFilePath);
        BindCardUploadDataRequest.ExtFormField extFormField = new BindCardUploadDataRequest.ExtFormField();
        extFormField.setMerchId(merchId);
        extFormField.setSignFileName(signFileName);
        bindCardUploadDataRequest.setExtFormField(extFormField);
        try {
            BindCardUploadDataResponse uploadDataResponse =
                    bindCardFileGwClient.uploadSignFile(bindCardUploadDataRequest);
            if (uploadDataResponse != null && TransResultStatus.SUCCESS.name().equals(uploadDataResponse.getStatus())) {
                return;
            }
        } catch (Exception e) {
            log.warn(UPLOAD_SIGN_FILE_ERROR, signFilePath, e);
        }
        throw new CjjServerException(ErrorRspCodeEnum.INVOKE_CHANNEL_ERROR.getCode(),
                ErrorRspCodeEnum.INVOKE_CHANNEL_ERROR.getMsg());
    }

    /**
     * 提交签约数据到渠道方
     *
     * @param event 撞库事件
     */
    private void submitSignData2Channel(Event event) {
        Map<String, String> eventData = event.getEventData();
        String signRequestFilePath = eventData.get(SIGN_REQ_FILE_PATH);
        String signFileName = eventData.get(SIGN_FILE_NAME);

        // 提交签约文件到渠道方
        submitSignFile(signRequestFilePath, signFileName, eventData.get(MERCH_ID));

        // 更新事件阶段状态
        eventData.put(EVENT_TAG, SilentSignEventTag.UPLOADED_SIGN_FILE.name());
        int nextHandleDay = configs.getValidationChannelSilentSignConfig().get(ValidationChannel.YEEPAY.name()).getNextHandleDay();
        event.setNextHandleTime(DateUtils.addDays(new Date(), nextHandleDay));
        eventService.updateByPrimaryKeySelective(event.getId(), event);
    }

    /**
     * 从文件网关下载签约结果
     *
     * @param event 撞库事件
     * @return 签约结果文件流
     */
    private List<String> downloadSignResultFromFileGW(Event event) throws IOException {
        Map<String, String> eventData = event.getEventData();
        String signFileName = eventData.get(SIGN_FILE_NAME);

        // 通过文件网关从渠道下载签约结果
        String ossPath = getArchivedFileOSSPath(signFileName, SIGN_RES_OSS_FILE_SUFFIX);
        BindCardDownloadDataResponse downloadResponse = downloadSignResultFromFileGW(signFileName, ossPath,
                eventData.get(MERCH_ID));

        boolean validDownload =
                downloadResponse != null && TransResultStatus.SUCCESS.name().equals(downloadResponse.getStatus());
        Validate.isTrue(validDownload, DOWNLOAD_SIGN_RESULT_RES_ERROR);

        // 从OSS桶读取签约结果
        int actualCount = NumberUtils.toInt(eventData.get(ACTUAL_COUNT));
        List<String> signResultList = getSignResultList(ossPath, actualCount);
        Validate.notEmpty(signResultList, READ_SIGN_RESULT_FILE_ERROR);

        // 更新事件阶段状态
        eventData.put(SIGN_RES_FILE_PATH, ossPath);
        eventData.put(EVENT_TAG, SilentSignEventTag.DOWNLOADED_SIGN_FILE.name());
        eventService.updateByPrimaryKeySelective(event.getId(), event);

        return signResultList;
    }

    /**
     * 从渠道方下载签约结果
     *
     * @param signFileName      签约文件
     * @param resultFileOSSPath 签约结果文件保存地址
     * @param merchId           商户号
     * @return 签约结果文件流
     */
    private BindCardDownloadDataResponse downloadSignResultFromFileGW(String signFileName,
                                                                      String resultFileOSSPath, String merchId) {
        BindCardDownloadDataRequest bindCardDownloadDataRequest = new BindCardDownloadDataRequest();
        bindCardDownloadDataRequest.setBizTypeEnumV2(BizTypeEnumV2.DOWNLOAD_SIGN_RESULT);
        bindCardDownloadDataRequest.setThirdPartyChannel(ThirdPartyChannel.YEECONTRACTPAY);
        bindCardDownloadDataRequest.setSrcFilePathId(signFileName);

        BindCardDownloadDataRequest.ExtFormField extFormField =
                new BindCardDownloadDataRequest.ExtFormField();
        extFormField.setResultFileOSSPath(resultFileOSSPath);
        extFormField.setMerchId(merchId);
        bindCardDownloadDataRequest.setExtFormField(extFormField);
        // 通过文件网关向渠道方发起下载签约结果请求
        try {
            return bindCardFileGwClient.downloadSignResult(bindCardDownloadDataRequest);
        } catch (Exception e) {
            throw new CjjServerException(ErrorRspCodeEnum.INVOKE_CHANNEL_ERROR.getCode(),
                    ErrorRspCodeEnum.INVOKE_CHANNEL_ERROR.getMsg());
        }
    }

    /**
     * 从OSS桶重新下载签约结果
     *
     * @param event 撞库事件
     * @return 签约结果
     */
    private List<String> downloadSignResultFromOSS(Event event) {
        Map<String, String> eventData = event.getEventData();
        int actualCount = NumberUtils.toInt(eventData.get(ACTUAL_COUNT));
        String signResponseFilePath = eventData.get(SIGN_RES_FILE_PATH);
        try {
            return getSignResultList(signResponseFilePath, actualCount);
        } catch (IOException e) {
            log.warn(READ_SIGN_RESULT_FILE_IO_ERROR, event.getEventNo(), e);
        } catch (Exception e) {
            log.warn(READ_SIGN_RESULT_FILE_IO_ERROR, event.getEventNo(), e);
            eventData.put(EVENT_TAG, SilentSignEventTag.UPLOADED_SIGN_FILE.name());
            eventService.updateByPrimaryKeySelective(event.getId(), event);
        }
        return null;
    }

    /**
     * 获取归档文件的oss路径
     *
     * @param originFileName 文件名
     * @return oss桶和路径
     */
    private String getArchivedFileOSSPath(String originFileName, String suffix) {
        LocalDateTime localDateTime = LocalDateTime.now();
        String dateTimeString = localDateTime.format(DateTimeFormatter.ofPattern(DATE_TIME_FORMAT));
        String date = dateTimeString.substring(0, 8);
        String time = dateTimeString.substring(8);
        return StringUtils.join(SIGN_CONTRACT_OSS_FOLDER, date, ADDRESS_SEPARATOR,
                originFileName, UNDERSCORE_SEPARATOR, time, UNDERSCORE_SEPARATOR, suffix);
    }

    /**
     * 将最后的签约结果更新到DB
     *
     * @param event          撞库事件
     * @param signResultList 签约结果列表
     */
    private void parseAndUpdateSignResult(Event event, List<String> signResultList) {

        // 检查读取到的签约内容是否有效
        Validate.notNull(signResultList, READ_SIGN_RESULT_FILE_ERROR);

        // 将签约结果解析并持久化到数据库
        Map<String, String> eventData = event.getEventData();
        int updateSignCount = parseAndUpdateSignResult(signResultList);

        // 如果更新记录条数和实际签约条数不一致，重新从渠道方下载签约结果
        boolean validUpdate = (signResultList.size() >= updateSignCount);
        if (!validUpdate) {
            eventData.put(EVENT_TAG, SilentSignEventTag.UPLOADED_SIGN_FILE.name());
            eventService.updateByPrimaryKeySelective(event.getId(), event);
        }
        Validate.isTrue(validUpdate, UPDATE_RESULT_COUNT_ERROR);

        // 更新事件状态
        eventData.put(EVENT_TAG, SilentSignEventTag.UPDATED_SIGN_RESULT.name());
        event.setEventHandleStatus(EventHandleStatusEnum.SUCCESS);
        eventService.updateByPrimaryKeySelective(event.getId(), event);
    }

    /**
     * 从OSS桶读取签约结果内容
     *
     * @param resultOSSPath OSS文件地址
     * @param actualCount   实际签约条数
     * @return 签约结果列表
     */
    private List<String> getSignResultList(String resultOSSPath, int actualCount) throws IOException {
        // 从OSS桶下载签约结果文件
        InputStream inputStream = ossService.downloadFile(signContractOssBucketName, resultOSSPath);
        Validate.notNull(inputStream, DOWNLOAD_SIGN_RESULT_FILE_ERROR);

        // 从签约结果文件流读取内容
        return getSignResultList(inputStream, actualCount);
    }

    /**
     * 从签约结果文件流读取签约结果
     *
     * @param inputStream 签约结果文件流
     * @return 签约结果
     */
    private List<String> getSignResultList(InputStream inputStream, int actualCount) throws IOException {
        if (inputStream == null) {
            return null;
        }
        @Cleanup InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
        @Cleanup BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
        List<String> contentList = Lists.newArrayList();
        String line;
        String firstLine = null;
        while ((line = bufferedReader.readLine()) != null) {
            if (firstLine == null) {
                firstLine = line;
                String headLine = StringUtils.join(SIGN_CARD_RES_CSV_FIELD_LIST, ",");
                boolean validResult = StringUtils.isNotBlank(firstLine) && headLine.equals(firstLine);
                Validate.isTrue(validResult, SIGN_RESULT_HEAD_LINE_ERROR);
            }
            contentList.add(line);
        }
        if (CollectionUtils.isNotEmpty(contentList)) {
            contentList.remove(0);
        }
        boolean validCount = CollectionUtils.isNotEmpty(contentList) && contentList.size() >= actualCount;
        Validate.isTrue(validCount, SIGN_RESULT_COUNT_ERROR);
        return contentList;
    }

    /**
     * 解析并更新签约结果
     *
     * @param signResultList 签约结果列表
     * @return 实际更新结果数量
     */
    private int parseAndUpdateSignResult(List<String> signResultList) {
        Validate.notEmpty(signResultList, READ_SIGN_RESULT_FILE_ERROR);
        int updatedCount = 0;
        for (String signResultData : signResultList) {
            String[] signTransArray = signResultData.split(CSV_SEPARATOR);
            boolean validSignResult = signTransArray.length == SIGN_CARD_RES_CSV_FIELD_NUM;

            Validate.isTrue(validSignResult, SIGN_RESULT_HEAD_LINE_ERROR);

            String identityId = signTransArray[SIGN_CARD_RES_CSV_FIELD_MAP.get(IDENTITY_ID)];
            String status = signTransArray[SIGN_CARD_RES_CSV_FIELD_MAP.get(STATUS)];
            String errCode = signTransArray[SIGN_CARD_RES_CSV_FIELD_MAP.get(ERR_CODE)];
            String errMsg = signTransArray[SIGN_CARD_RES_CSV_FIELD_MAP.get(ERR_MSG)];
            Optional<PaymentTransInfo> optionalPaymentTransInfo = paymentTransRepository.getByOrderNo(identityId);

            Validate.isTrue(optionalPaymentTransInfo.isPresent(), SIGN_TRANS_NOT_FOUND);

            PaymentTransInfo paymentTransInfo = optionalPaymentTransInfo.get();
            paymentTransInfo.setResult(STATUS_MAP.get(status));
            paymentTransInfo.setThirdPartyCode(errCode);
            Integer hbCode;
            if (TransResultStatus.SUCCESS.name().equals(paymentTransInfo.getResult())) {
                hbCode = NumberUtils.toInt(BizResponseCodeEnum.BIZ_SUCCESS.getCode());
            } else {
                hbCode = dictService.getHbCode(DictCodeEnum.YEEPAY_BATCH_SIGN_CARD, errCode);
            }
            paymentTransInfo.setHbCode(hbCode);
            paymentTransInfo.setThirdPartyMessage(errMsg);
            // 协议签约扩展参数
            PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
            PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
            if (signContractNoLog == null) {
                signContractNoLog = new PaymentTransInfo.SignContractNoLog();
            }
            if (TransResultStatus.SUCCESS.name().equals(paymentTransInfo.getResult()) && StringUtils.isNotBlank(identityId)) {
                signContractNoLog.setContractNo(identityId);
            }
            signContractNoLog.setPreStatus(paymentTransInfo.getResult());
            signContractNoLog.setStatusOriginal(paymentTransInfo.getResult());
            extend.setSignContractNoLog(signContractNoLog);
            bindCardRepository.updateSignContract(paymentTransInfo, TransResultStatus.UNKNOWN);
            updatedCount++;
        }
        return updatedCount;
    }

}
