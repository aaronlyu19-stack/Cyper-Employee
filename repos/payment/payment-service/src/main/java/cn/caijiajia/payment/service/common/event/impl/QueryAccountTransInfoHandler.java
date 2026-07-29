package cn.caijiajia.payment.service.common.event.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import javax.validation.Valid;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.paygw.IAccountDataSyncPayGwClient;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.EventHandleStatusEnum;
import cn.caijiajia.payment.common.enums.EventHandlerTypeEnum;
import cn.caijiajia.payment.common.enums.TaskStatusEnum;
import cn.caijiajia.payment.common.enums.TaskTypeEnum;
import cn.caijiajia.payment.domain.bo.account.ExecDataSyncInput;
import cn.caijiajia.payment.domain.bo.account.ExecDataSyncOutput;
import cn.caijiajia.payment.domain.bo.account.GetDataSourceInfoInput;
import cn.caijiajia.payment.domain.bo.account.GetDataSourceInfoOutput;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.EventHandleResult;
import cn.caijiajia.payment.domain.bo.common.event.QueryAccountTransInfoEventInput;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.account.TaskDo;
import cn.caijiajia.payment.repository.manager.master.IAccountInfoRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountTransInfoRepository;
import cn.caijiajia.payment.repository.manager.master.ITaskRepository;
import cn.caijiajia.payment.service.SupportEventHandler;
import cn.caijiajia.payment.service.account.IAccountDataService;
import cn.caijiajia.payment.service.common.event.IEventHandler;
import cn.caijiajia.payment.service.common.event.IEventService;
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

@Slf4j
@Service
@SupportEventHandler(EventHandlerTypeEnum.QUERY_ACCOUNT_TRANS_INFO)
public class QueryAccountTransInfoHandler implements IEventHandler {

    private static final String EVENT_DATA_KEY_PAYMENT_TASK_NO = "taskNo";
    private static final String EVENT_DATA_KEY_PAYMENT_TASK_TYPE = "taskType";

    /**
     * 当前页码
     */
    private static final String EVENT_DATA_KEY_PAGE_INFO_CURRENT_PAGE = "pageInfoCurrentPage";
    /**
     * 每页数据量
     */
    private static final String EVENT_DATA_KEY_PAGE_INFO_PAGE_SIZE = "pageInfoPageSize";

    /**
     * task 执行次数限制
     */
    private static final String EVENT_DATA_KEY_TASK_EXE_COUNT_LIMIT = "taskExeCountLimit";

    /**
     * task 对应 event 执行失败重试次数限制
     */
    private static final String EVENT_DATA_KEY_TASK_FAIL_RETRY_EXE_COUNT_LIMIT = "taskFailRetryExeCountLimit";

    private static final String EVENT_RETRY_HANDLE_MSG_PAYMENT_TRADING_NOT_FINAL = "task 任务状态更新失败";

    @Autowired
    private ITaskRepository taskRepository;

    @Autowired
    private IAccountDataService accountDataService;

    @Autowired
    private IAccountInfoRepository accountInfoRepository;

    @Autowired
    private IAccountDataSyncPayGwClient accountDataSyncPayGwClient;

    @Autowired
    private IEventService eventService;

    @Autowired
    private IAccountTransInfoRepository accountTransInfoRepository;

    /**
     * 构建 event
     *
     * @param queryAccountTransInfoEventInput
     * @return
     */
    public static Event buildEvent(@Valid QueryAccountTransInfoEventInput queryAccountTransInfoEventInput) {
        String bizSerial = queryAccountTransInfoEventInput.getTaskTypeEnum().getCode() + "_" + queryAccountTransInfoEventInput.getTaskNo();
        Event event = new Event(EventHandlerTypeEnum.QUERY_ACCOUNT_TRANS_INFO.name(), buildEventData(queryAccountTransInfoEventInput), bizSerial, queryAccountTransInfoEventInput.getTaskNo());
        event.setNextHandleTime(DateUtils.addSeconds(new Date(), queryAccountTransInfoEventInput.getNextHandleTimeDelayTimeSeconds()));
        event.setEventNo(bizSerial);
        event.setEventHandleStatus(EventHandleStatusEnum.INIT);
        return event;
    }

    @Override
    public Event buildEvent(Map<String, String> eventData, String eventNo, String bizSerial, Integer nextHandleTime) {
        return null;
    }

    @Override
    public EventHandleResult handle(Event event) throws CjjServerException {
        preCheck(event);

        String taskNo = event.getEventData().get(EVENT_DATA_KEY_PAYMENT_TASK_NO);
        String taskType = event.getEventData().get(EVENT_DATA_KEY_PAYMENT_TASK_TYPE);
        TaskDo taskDoDb = taskRepository.getByUKTaskTypeNo(TaskTypeEnum.valueOf(taskType), taskNo);

        long startTimeMillis = System.currentTimeMillis();
        log.info("QueryAccountTransInfoHandler handle start eventNo={}, taskNo={}", event.getEventNo(), taskNo);

        // 预处理
        EventHandleResult eventHandleResult = preExecTask(taskDoDb);
        if (!Objects.isNull(eventHandleResult)) {
            return eventHandleResult;
        }

        TaskDo.ExtJson extJson = taskDoDb.getExtJson();
        String accountId = extJson.getAccountId();
        Date bizDate = extJson.getBizDate();
        String currentPageStr = event.getEventData().get(EVENT_DATA_KEY_PAGE_INFO_CURRENT_PAGE);
        String pageSizeStr = event.getEventData().get(EVENT_DATA_KEY_PAGE_INFO_PAGE_SIZE);
        ExecDataSyncOutput execDataSyncOutput = execDataSync(accountId, taskDoDb, bizDate, currentPageStr, pageSizeStr);

        long executionTimeMillis = System.currentTimeMillis();
        log.info("QueryAccountTransInfoHandler handle execution eventNo={}, taskNo={}, executionTime={}", event.getEventNo(), taskNo, executionTimeMillis - startTimeMillis);

        TransResultStatus transResultStatusEnum = execDataSyncOutput.getTransResultStatusEnum();
        if (TransResultStatus.FAILED.equals(transResultStatusEnum)) {
            if (event.getHandledTimes() >= Integer.valueOf(event.getEventData().get(EVENT_DATA_KEY_TASK_FAIL_RETRY_EXE_COUNT_LIMIT))) {
                // event 执行超过限制，则将任务重置为失败状态，待下次重新执行
                TaskDo updateTaskDoRecordFail = new TaskDo();
                updateTaskDoRecordFail.setId(taskDoDb.getId());
                updateTaskDoRecordFail.setTaskStatus(TaskStatusEnum.FAILED);
                taskRepository.updateByPrimaryKeySelective(updateTaskDoRecordFail);
                // 处理失败时清理当前event
                return EventHandleResult.success();
            }
            return EventHandleResult.fail("接口调用失败");
        }

        if (!execDataSyncOutput.isHasNextPage()
                && TransResultStatus.SUCCESS.equals(transResultStatusEnum)) {
            TaskDo updateTaskDoRecordSuccess = new TaskDo();
            updateTaskDoRecordSuccess.setId(taskDoDb.getId());
            if (extJson.getExeCount() < Integer.valueOf(event.getEventData().get(EVENT_DATA_KEY_TASK_EXE_COUNT_LIMIT))) {
                updateTaskDoRecordSuccess.setTaskStatus(TaskStatusEnum.RETRY);
            } else {
                updateTaskDoRecordSuccess.setTaskStatus(TaskStatusEnum.SUCCESS);
            }

            if (taskRepository.updateByPrimaryKeySelective(updateTaskDoRecordSuccess) <= 0) {
                // payment_trans 记录不存在
                return EventHandleResult.fail("task 任务状态更新失败");
            }
            return EventHandleResult.success();
        }

        // 交易明细信息
        Event eventRecord = new Event();
        Map<String, String> eventData = event.getEventData();
        String currentPage = eventData.get(EVENT_DATA_KEY_PAGE_INFO_CURRENT_PAGE);
        eventData.put(EVENT_DATA_KEY_PAGE_INFO_CURRENT_PAGE, String.valueOf(Integer.valueOf(currentPage).intValue() + 1));
        eventData.put(EVENT_DATA_KEY_PAGE_INFO_PAGE_SIZE, String.valueOf(1000));
        eventRecord.setEventData(eventData);
        eventService.updateByPrimaryKeySelective(event.getId(), eventRecord);
        return EventHandleResult.retry("交易信息未同步完成");

    }

    private ExecDataSyncOutput execDataSync(String accountId, TaskDo taskDoDB, Date bizDate, String currentPage, String pageSize) {

        AccountInfoDo accountInfoDoDB = accountInfoRepository.getByUKAccountId(accountId);
        GetDataSourceInfoOutput dataSourceInfo = getDataSourceInfo(accountInfoDoDB, taskDoDB, bizDate);

        if (Objects.isNull(dataSourceInfo)
                || Objects.isNull(dataSourceInfo.getDataSourceConfig())) {
            log.info("dataSourceInfo is null execDataSync accountId={}", accountId);
            return ExecDataSyncOutput.builder()
                    .transResultStatusEnum(TransResultStatus.FAILED)
                    .build();
        }

        ExecDataSyncInput execDataSyncInput = ExecDataSyncInput.builder()
                .dataSourceConfig(dataSourceInfo.getDataSourceConfig())
                .accountInfoDo(accountInfoDoDB)
                .taskDo(taskDoDB)
                .bizDate(bizDate)
                .currentPage(Integer.valueOf(currentPage))
                .pageSize(Integer.valueOf(pageSize))
                .build();
        ExecDataSyncOutput execDataSyncOutput;
        try {
            execDataSyncOutput = accountDataService.execTransInfoDataSync(execDataSyncInput);
        } catch (Exception e) {
            log.warn("execTransInfoDataSync 异常", e);
            execDataSyncOutput = ExecDataSyncOutput.builder()
                    .transResultStatusEnum(TransResultStatus.FAILED)
                    .build();
        }

        return execDataSyncOutput;
    }

    private GetDataSourceInfoOutput getDataSourceInfo(AccountInfoDo accountInfoDoDB, TaskDo taskDoDB, Date bizDate) {
        GetDataSourceInfoInput getDataSourceInfoInput = GetDataSourceInfoInput.builder()
                .accountInfoDo(accountInfoDoDB)
                .taskTypeEnum(taskDoDB.getTaskType())
                .transDate(bizDate)
                .build();
        GetDataSourceInfoOutput dataSourceInfoOutput = accountDataService.getDataSourceInfo(getDataSourceInfoInput);

        return dataSourceInfoOutput;
    }

    /**
     * 构建 event data 参数
     *
     * @param queryAccountTransInfoEventInput
     * @return
     */
    private static Map<String, String> buildEventData(QueryAccountTransInfoEventInput queryAccountTransInfoEventInput) {
        HashMap<String, String> eventData = Maps.newHashMap();

        // taskNo
        eventData.put(EVENT_DATA_KEY_PAYMENT_TASK_NO, queryAccountTransInfoEventInput.getTaskNo());
        eventData.put(EVENT_DATA_KEY_PAYMENT_TASK_TYPE, queryAccountTransInfoEventInput.getTaskTypeEnum().getCode());
        // todo-gzz error 分页信息外部可设定
        eventData.put(EVENT_DATA_KEY_PAGE_INFO_CURRENT_PAGE, String.valueOf(1));
        eventData.put(EVENT_DATA_KEY_PAGE_INFO_PAGE_SIZE,  String.valueOf(1000));
        // 设置任务执行次数
        eventData.put(EVENT_DATA_KEY_TASK_EXE_COUNT_LIMIT, String.valueOf(queryAccountTransInfoEventInput.getTaskExeCountLimitValue()));
        // task 对应 event 执行失败重试次数限制
        eventData.put(EVENT_DATA_KEY_TASK_FAIL_RETRY_EXE_COUNT_LIMIT,  String.valueOf(queryAccountTransInfoEventInput.getTaskFailRetryExeCountLimitValue()));

        return eventData;
    }

    private void preCheck(Event event) {
        Args.notNull(event, "event");

        Optional<EventHandlerTypeEnum> handlerTypeEnumOptional = Enums.getIfPresent(EventHandlerTypeEnum.class, event.getEventType());
        if (!handlerTypeEnumOptional.isPresent()
                || !EventHandlerTypeEnum.QUERY_ACCOUNT_TRANS_INFO.equals(handlerTypeEnumOptional.get())) {
            throw new CjjServerException(ErrorRspCodeEnum.HANDLE_NOT_EXECUTE_EVENT_ERROR.getCode(), String.format(ErrorRspCodeEnum.HANDLE_NOT_EXECUTE_EVENT_ERROR.getMsg(), event.getEventType()));
        }
        if (MapUtils.isEmpty(event.getEventData())) {
            log.info(EventHandlerTypeEnum.QUERY_ACCOUNT_TRANS_INFO.name() + "eventData is null, eventNo={}", event.getEventNo());
            throw new CjjServerException(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getCode(), String.format(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getMsg(), "event data"));
        }
        String taskNo = event.getEventData().get(EVENT_DATA_KEY_PAYMENT_TASK_NO);
        String taskType = event.getEventData().get(EVENT_DATA_KEY_PAYMENT_TASK_TYPE);
        if (StringUtils.isBlank(taskNo)
                || StringUtils.isBlank(taskType)) {
            log.error(EventHandlerTypeEnum.QUERY_ACCOUNT_TRANS_INFO.name() + "eventData taskNo or taskType is null, eventNo={}", event.getEventNo());
            throw new CjjServerException(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getCode(), String.format(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getMsg(), EVENT_DATA_KEY_PAYMENT_TASK_NO));
        }
    }

    private EventHandleResult preExecTask(TaskDo taskDoDb) {

        if (Objects.isNull(taskDoDb)
                || TaskStatusEnum.isFinal(taskDoDb.getTaskStatus())) {
            // 终态
            return EventHandleResult.success();
        }

        TaskDo updateTaskDoRecord = new TaskDo();
        updateTaskDoRecord.setId(taskDoDb.getId());
        updateTaskDoRecord.setTaskStatus(TaskStatusEnum.HANDING);
        // 同步交易结果
        TaskDo.ExtJson extJson = taskDoDb.getExtJson();
        extJson.setExeCount(extJson.getExeCount() + 1);
        updateTaskDoRecord.setExtJson(extJson);
        if (taskRepository.updateByPrimaryKeySelective(updateTaskDoRecord) <= 0) {
            // payment_trans 记录不存在
            return EventHandleResult.fail("task 任务状态更新失败");
        }

        taskDoDb.setExtJson(updateTaskDoRecord.fetchExtend());

        return null;
    }
}
