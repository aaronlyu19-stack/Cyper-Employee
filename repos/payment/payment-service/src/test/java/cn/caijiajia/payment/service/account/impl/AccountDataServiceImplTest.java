package cn.caijiajia.payment.service.account.impl;


import cn.caijiajia.payment.client.feign.paygw.IAccountDataSyncPayGwClient;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountBalanceInfoPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountBalanceInfoPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountTransInfoPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountTransInfoPayGwResponse;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.AccountDataSyncConfig;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.*;
import cn.caijiajia.payment.domain.bo.account.*;
import cn.caijiajia.payment.domain.bo.account.converter.AccountInfoConverter;
import cn.caijiajia.payment.domain.bo.common.dataphin.ExecDataPhinTaskInput;
import cn.caijiajia.payment.domain.bo.common.dataphin.ExecDataPhinTaskOutput;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.dto.account.*;
import cn.caijiajia.payment.repository.dto.TEvent;
import cn.caijiajia.payment.repository.manager.master.*;
import cn.caijiajia.payment.service.base.BaseMockTest;
import cn.caijiajia.payment.service.common.dataphin.IDataphinTaskService;
import cn.caijiajia.payment.service.common.event.IEventService;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import org.apache.commons.lang3.time.DateUtils;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Date;
import java.util.Objects;

public class AccountDataServiceImplTest extends BaseMockTest {

    @InjectMocks
    private AccountDataServiceImpl accountDataService;

    @Mock
    private AccountDataServiceImpl accountDataServiceImpl;

    @Mock
    private IAccountInfoRepository accountInfoRepository;

    @Mock
    private IAccountTransInfoRepository accountTransInfoRepository;

    @Mock
    private IEventService eventService;

    @Mock
    private ITaskRepository taskRepository;

    @Mock
    private IEventRepository eventRepository;

    @Mock
    private SequenceClient sequenceClient;

    @Mock
    private AccountInfoConverter accountInfoConverter;

    @Mock
    private IAccountElectronicBillInfoRepository accountElectronicBillInfoRepository;

    @Mock
    private IAccountBalanceInfoRepository accountBalanceInfoRepository;

    @Mock
    private PaymentConfigs paymentConfigs;

    @Mock
    private IAccountDataSyncPayGwClient accountDataSyncPayGwClient;

    @Mock
    private IDataphinTaskService dataphinTaskService;

    private AccountInfoDo buildAccountInfoDo() {
        String jsonString = toJsonString("mockData/account/AccountInfoDo.json");
        return JSONObject.parseObject(jsonString, AccountInfoDo.class);
    }

    private PageInfo<AccountTransInfoDo> buildAccountTransInfoPageDo() {
        String jsonString = toJsonString("mockData/account/AccountTransInfoPageDo.json");
        return JSONObject.parseObject(jsonString, PageInfo.class);
    }

    private PageInfo<AccountElectronicBillInfoDo> buildAccountElectronicBillInfoDoPage() {
        String jsonString = toJsonString("mockData/account/AccountElectronicBillInfoDoPage.json");
        return JSONObject.parseObject(jsonString, PageInfo.class);
    }

    private PageInfo<AccountBalanceInfoDo> buildAccountBalanceInfoDoPage() {
        String jsonString = toJsonString("mockData/account/AccountBalanceInfoDoPage.json");
        return JSONObject.parseObject(jsonString, PageInfo.class);
    }

    private AccountInfoBo buildAccountInfoBo() {
        String jsonString = toJsonString("mockData/account/AccountInfoBo.json");
        return JSONObject.parseObject(jsonString, AccountInfoBo.class);
    }

    private CreatAccountDataSyncTaskInput buildCreatAccountTransDataSyncTaskInput() {
        String jsonString = toJsonString("mockData/account/CreatAccountTransDataSyncTaskInput.json");
        return JSONObject.parseObject(jsonString, CreatAccountDataSyncTaskInput.class);
    }

    private CreatAccountDataSyncTaskOutput buildCreatAccountDataSyncTaskOutput() {
        String jsonString = toJsonString("mockData/account/CreatAccountTransDataSyncTaskOutput.json");
        return JSONObject.parseObject(jsonString, CreatAccountDataSyncTaskOutput.class);
    }

    private TaskDo buildTaskTransDataSync() {
        String jsonString = toJsonString("mockData/account/TaskTransDataSync.json");
        return JSONObject.parseObject(jsonString, TaskDo.class);
    }

    private TEvent buildEventTransDataSync() {
        String jsonString = toJsonString("mockData/account/EventTransDataSync.json");
        return JSONObject.parseObject(jsonString, TEvent.class);
    }

    private AccountDataSyncConfig buildConfigAccountDataSyncConfig() {
        String jsonString = toJsonString("mockData/account/AccountDataSyncConfig.json");
        return JSONObject.parseObject(jsonString, AccountDataSyncConfig.class);
    }

    private QueryAccountBalanceInfoPayGwResponse buildQueryAccountBalanceInfoPayGwResponse() {
        String jsonString = toJsonString("mockData/account/QueryAccountBalanceInfoPayGwResponse.json");
        return JSONObject.parseObject(jsonString, QueryAccountBalanceInfoPayGwResponse.class);
    }

    @Test
    public void testGetTransInfoDetail() {
        QueryAccountDataInput queryAccountDataInput = new QueryAccountDataInput();
        queryAccountDataInput.setAccountType(AccountTypeV2Enum.ACCOUNT_BOOK);
        queryAccountDataInput.setBankType("CMB");
        queryAccountDataInput.setAccountNo("test-001");

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("test-001");

        Mockito.when(accountInfoRepository.getByUKAccountTypeNo(Mockito.any(AccountTypeV2Enum.class), Mockito.anyString(), Mockito.anyString())).thenReturn(null);
        Mockito.when(accountInfoRepository.insertSelective(Mockito.any(AccountInfoDo.class))).thenReturn(1);
        Mockito.when(accountDataServiceImpl.creatAccountDataSyncTask(Mockito.any())).thenReturn(buildCreatAccountDataSyncTaskOutput());
        Mockito.when(taskRepository.getByUKTaskTypeNo(Mockito.any(TaskTypeEnum.class), Mockito.anyString())).thenReturn(buildTaskTransDataSync());
        Mockito.when(eventRepository.getEventWithBlobsByUniqueKeyEventNo(Mockito.anyString())).thenReturn(buildEventTransDataSync());
        Mockito.when(eventService.insertEvent(Mockito.any(Event.class), Mockito.anyString())).thenReturn(1);
        Mockito.when(sequenceClient.getNormalSeqNum(Mockito.any())).thenReturn(1000L);
        Mockito.when(accountInfoConverter.mappingAccountInfoDo2Bo(Mockito.any())).thenReturn(buildAccountInfoBo());
        Mockito.when(accountTransInfoRepository.listByAccountIdStartEndDate(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(buildAccountTransInfoPageDo());

        QueryAccountDataOutput<AccountTransInfoBo> actualOutput = accountDataService.getTransInfoDetail(queryAccountDataInput);

        Assert.assertTrue(actualOutput.getDataPageInfo() != null);
    }

    @Test
    public void testGetTransInfoDetailRefreshAccountInfo() {
        QueryAccountDataInput queryAccountDataInput = new QueryAccountDataInput();
        queryAccountDataInput.setAccountType(AccountTypeV2Enum.ACCOUNT_BOOK);
        queryAccountDataInput.setBankType("CMB");
        queryAccountDataInput.setAccountNo("test-001");

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("test-001");

        Mockito.when(accountInfoRepository.getByUKAccountTypeNo(Mockito.any(AccountTypeV2Enum.class), Mockito.anyString(), Mockito.anyString())).thenReturn(buildAccountInfoDo());
        Mockito.when(accountDataServiceImpl.creatAccountDataSyncTask(Mockito.any())).thenReturn(buildCreatAccountDataSyncTaskOutput());
        Mockito.when(taskRepository.getByUKTaskTypeNo(Mockito.any(TaskTypeEnum.class), Mockito.anyString())).thenReturn(buildTaskTransDataSync());
        Mockito.when(eventRepository.getEventWithBlobsByUniqueKeyEventNo(Mockito.anyString())).thenReturn(buildEventTransDataSync());
        Mockito.when(eventService.insertEvent(Mockito.any(Event.class), Mockito.anyString())).thenReturn(1);
        Mockito.when(sequenceClient.getNormalSeqNum(Mockito.any())).thenReturn(1000L);
        Mockito.when(accountInfoConverter.mappingAccountInfoDo2Bo(Mockito.any())).thenReturn(buildAccountInfoBo());
        Mockito.when(accountTransInfoRepository.listByAccountIdStartEndDate(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(buildAccountTransInfoPageDo());

        QueryAccountDataOutput<AccountTransInfoBo> actualOutput = accountDataService.getTransInfoDetail(queryAccountDataInput);

        Assert.assertTrue(actualOutput.getDataPageInfo() != null);
    }

    @Test
    public void testGetTransInfoDetailCreatAccountDataSyncTask() {
        QueryAccountDataInput queryAccountDataInput = new QueryAccountDataInput();
        queryAccountDataInput.setAccountType(AccountTypeV2Enum.ACCOUNT_BOOK);
        queryAccountDataInput.setBankType("CMB");
        queryAccountDataInput.setAccountNo("test-001");

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("test-001");

        Mockito.when(accountInfoRepository.getByUKAccountTypeNo(Mockito.any(AccountTypeV2Enum.class), Mockito.anyString(), Mockito.anyString())).thenReturn(buildAccountInfoDo());
        Mockito.when(accountDataServiceImpl.creatAccountDataSyncTask(Mockito.any())).thenReturn(buildCreatAccountDataSyncTaskOutput());
        TaskDo taskDo = buildTaskTransDataSync();
        taskDo.setTaskStatus(TaskStatusEnum.INIT);
        Mockito.when(taskRepository.getByUKTaskTypeNo(Mockito.any(TaskTypeEnum.class), Mockito.anyString())).thenReturn(taskDo);
        Mockito.when(eventRepository.getEventWithBlobsByUniqueKeyEventNo(Mockito.anyString())).thenReturn(buildEventTransDataSync());
        Mockito.when(eventService.insertEvent(Mockito.any(Event.class), Mockito.anyString())).thenReturn(1);
        Mockito.when(sequenceClient.getNormalSeqNum(Mockito.any())).thenReturn(1000L);
        Mockito.when(accountInfoConverter.mappingAccountInfoDo2Bo(Mockito.any())).thenReturn(buildAccountInfoBo());
        Mockito.when(accountTransInfoRepository.listByAccountIdStartEndDate(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(buildAccountTransInfoPageDo());

        QueryAccountDataOutput<AccountTransInfoBo> actualOutput = accountDataService.getTransInfoDetail(queryAccountDataInput);

        Assert.assertTrue(actualOutput.getDataPageInfo() != null);
    }

    @Test
    public void testGetElectronicBillInfo() {
        QueryAccountDataInput queryAccountDataInput = new QueryAccountDataInput();
        queryAccountDataInput.setAccountType(AccountTypeV2Enum.ACCOUNT_BOOK);
        queryAccountDataInput.setBankType("CMB");
        queryAccountDataInput.setAccountNo("test-001");

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("test-001");

        Mockito.when(accountInfoRepository.getByUKAccountTypeNo(Mockito.any(AccountTypeV2Enum.class), Mockito.anyString(), Mockito.anyString())).thenReturn(null);
        Mockito.when(accountInfoRepository.insertSelective(Mockito.any(AccountInfoDo.class))).thenReturn(1);
        Mockito.when(accountDataServiceImpl.creatAccountDataSyncTask(Mockito.any())).thenReturn(buildCreatAccountDataSyncTaskOutput());
        Mockito.when(taskRepository.getByUKTaskTypeNo(Mockito.any(TaskTypeEnum.class), Mockito.anyString())).thenReturn(buildTaskTransDataSync());
        Mockito.when(eventRepository.getEventWithBlobsByUniqueKeyEventNo(Mockito.anyString())).thenReturn(buildEventTransDataSync());
        Mockito.when(eventService.insertEvent(Mockito.any(Event.class), Mockito.anyString())).thenReturn(1);
        Mockito.when(sequenceClient.getNormalSeqNum(Mockito.any())).thenReturn(1000L);
        Mockito.when(accountInfoConverter.mappingAccountInfoDo2Bo(Mockito.any())).thenReturn(buildAccountInfoBo());

        Mockito.when(accountElectronicBillInfoRepository.listByAccountIdStartEndDate(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(buildAccountElectronicBillInfoDoPage());

        QueryAccountDataOutput<AccountElectronicBillInfoBo> accountDataOutput = accountDataService.getElectronicBillInfo(queryAccountDataInput);

        Assert.assertTrue(accountDataOutput.getDataPageInfo() != null);
    }

    @Test
    public void testGetElectronicBillInfoRefreshAccountInfo() {
        QueryAccountDataInput queryAccountDataInput = new QueryAccountDataInput();
        queryAccountDataInput.setAccountType(AccountTypeV2Enum.ACCOUNT_BOOK);
        queryAccountDataInput.setBankType("CMB");
        queryAccountDataInput.setAccountNo("test-001");

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("test-001");

        Mockito.when(accountInfoRepository.getByUKAccountTypeNo(Mockito.any(AccountTypeV2Enum.class), Mockito.anyString(), Mockito.anyString())).thenReturn(buildAccountInfoDo());
        Mockito.when(accountDataServiceImpl.creatAccountDataSyncTask(Mockito.any())).thenReturn(buildCreatAccountDataSyncTaskOutput());
        Mockito.when(taskRepository.getByUKTaskTypeNo(Mockito.any(TaskTypeEnum.class), Mockito.anyString())).thenReturn(buildTaskTransDataSync());
        Mockito.when(eventRepository.getEventWithBlobsByUniqueKeyEventNo(Mockito.anyString())).thenReturn(buildEventTransDataSync());
        Mockito.when(eventService.insertEvent(Mockito.any(Event.class), Mockito.anyString())).thenReturn(1);
        Mockito.when(sequenceClient.getNormalSeqNum(Mockito.any())).thenReturn(1000L);
        Mockito.when(accountInfoConverter.mappingAccountInfoDo2Bo(Mockito.any())).thenReturn(buildAccountInfoBo());
        Mockito.when(accountElectronicBillInfoRepository.listByAccountIdStartEndDate(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(buildAccountElectronicBillInfoDoPage());

        QueryAccountDataOutput<AccountElectronicBillInfoBo> accountDataOutput = accountDataService.getElectronicBillInfo(queryAccountDataInput);

        Assert.assertTrue(accountDataOutput.getDataPageInfo() != null);
    }

    @Test
    public void testGetElectronicBillInfoCreatAccountDataSyncTask() {
        QueryAccountDataInput queryAccountDataInput = new QueryAccountDataInput();
        queryAccountDataInput.setAccountType(AccountTypeV2Enum.ACCOUNT_BOOK);
        queryAccountDataInput.setBankType("CMB");
        queryAccountDataInput.setAccountNo("test-001");

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("test-001");

        Mockito.when(accountInfoRepository.getByUKAccountTypeNo(Mockito.any(AccountTypeV2Enum.class), Mockito.anyString(), Mockito.anyString())).thenReturn(buildAccountInfoDo());
        Mockito.when(accountDataServiceImpl.creatAccountDataSyncTask(Mockito.any())).thenReturn(buildCreatAccountDataSyncTaskOutput());
        TaskDo taskDo = buildTaskTransDataSync();
        taskDo.setTaskStatus(TaskStatusEnum.INIT);
        Mockito.when(taskRepository.getByUKTaskTypeNo(Mockito.any(TaskTypeEnum.class), Mockito.anyString())).thenReturn(taskDo);
        Mockito.when(eventRepository.getEventWithBlobsByUniqueKeyEventNo(Mockito.anyString())).thenReturn(buildEventTransDataSync());
        Mockito.when(eventService.insertEvent(Mockito.any(Event.class), Mockito.anyString())).thenReturn(1);
        Mockito.when(sequenceClient.getNormalSeqNum(Mockito.any())).thenReturn(1000L);
        Mockito.when(accountInfoConverter.mappingAccountInfoDo2Bo(Mockito.any())).thenReturn(buildAccountInfoBo());
        Mockito.when(accountElectronicBillInfoRepository.listByAccountIdStartEndDate(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(buildAccountElectronicBillInfoDoPage());

        QueryAccountDataOutput<AccountElectronicBillInfoBo> accountDataOutput = accountDataService.getElectronicBillInfo(queryAccountDataInput);

        Assert.assertTrue(accountDataOutput.getDataPageInfo() != null);
    }

    @Test
    public void testGetBalanceInfo() {
        QueryAccountDataInput queryAccountDataInput = new QueryAccountDataInput();
        queryAccountDataInput.setAccountType(AccountTypeV2Enum.ACCOUNT_BOOK);
        queryAccountDataInput.setBankType("CMB");
        queryAccountDataInput.setAccountNo("test-001");

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("test-001");

        Mockito.when(accountInfoRepository.getByUKAccountTypeNo(Mockito.any(AccountTypeV2Enum.class), Mockito.anyString(), Mockito.anyString())).thenReturn(null);
        Mockito.when(accountInfoRepository.insertSelective(Mockito.any(AccountInfoDo.class))).thenReturn(1);
        Mockito.when(accountDataServiceImpl.creatAccountDataSyncTask(Mockito.any())).thenReturn(buildCreatAccountDataSyncTaskOutput());
        Mockito.when(taskRepository.getByUKTaskTypeNo(Mockito.any(TaskTypeEnum.class), Mockito.anyString())).thenReturn(buildTaskTransDataSync());
        Mockito.when(eventRepository.getEventWithBlobsByUniqueKeyEventNo(Mockito.anyString())).thenReturn(buildEventTransDataSync());
        Mockito.when(eventService.insertEvent(Mockito.any(Event.class), Mockito.anyString())).thenReturn(1);
        Mockito.when(sequenceClient.getNormalSeqNum(Mockito.any())).thenReturn(1000L);
        Mockito.when(accountInfoConverter.mappingAccountInfoDo2Bo(Mockito.any())).thenReturn(buildAccountInfoBo());

        Mockito.when(accountBalanceInfoRepository.listByAccountIdStartEndDate(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(buildAccountBalanceInfoDoPage());

        QueryAccountDataOutput<AccountBalanceInfoBo> accountDataOutput = accountDataService.getBalanceInfo(queryAccountDataInput);

        Assert.assertTrue(accountDataOutput.getDataPageInfo() != null);
    }

    @Test
    public void testGetBalanceInfoRefreshAccountInfo() {
        QueryAccountDataInput queryAccountDataInput = new QueryAccountDataInput();
        queryAccountDataInput.setAccountType(AccountTypeV2Enum.ACCOUNT_BOOK);
        queryAccountDataInput.setBankType("CMB");
        queryAccountDataInput.setAccountNo("test-001");

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("test-001");

        Mockito.when(accountInfoRepository.getByUKAccountTypeNo(Mockito.any(AccountTypeV2Enum.class), Mockito.anyString(), Mockito.anyString())).thenReturn(buildAccountInfoDo());
        Mockito.when(accountDataServiceImpl.creatAccountDataSyncTask(Mockito.any())).thenReturn(buildCreatAccountDataSyncTaskOutput());
        Mockito.when(taskRepository.getByUKTaskTypeNo(Mockito.any(TaskTypeEnum.class), Mockito.anyString())).thenReturn(buildTaskTransDataSync());
        Mockito.when(eventRepository.getEventWithBlobsByUniqueKeyEventNo(Mockito.anyString())).thenReturn(buildEventTransDataSync());
        Mockito.when(eventService.insertEvent(Mockito.any(Event.class), Mockito.anyString())).thenReturn(1);
        Mockito.when(sequenceClient.getNormalSeqNum(Mockito.any())).thenReturn(1000L);
        Mockito.when(accountInfoConverter.mappingAccountInfoDo2Bo(Mockito.any())).thenReturn(buildAccountInfoBo());
        Mockito.when(accountBalanceInfoRepository.listByAccountIdStartEndDate(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(buildAccountBalanceInfoDoPage());

        QueryAccountDataOutput<AccountBalanceInfoBo> accountDataOutput = accountDataService.getBalanceInfo(queryAccountDataInput);

        Assert.assertTrue(accountDataOutput.getDataPageInfo() != null);
    }

    @Test
    public void testGetBalanceInfoCreatAccountDataSyncTask() {
        QueryAccountDataInput queryAccountDataInput = new QueryAccountDataInput();
        queryAccountDataInput.setAccountType(AccountTypeV2Enum.ACCOUNT_BOOK);
        queryAccountDataInput.setBankType("CMB");
        queryAccountDataInput.setAccountNo("test-001");

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("test-001");

        Mockito.when(accountInfoRepository.getByUKAccountTypeNo(Mockito.any(AccountTypeV2Enum.class), Mockito.anyString(), Mockito.anyString())).thenReturn(buildAccountInfoDo());
        Mockito.when(accountDataServiceImpl.creatAccountDataSyncTask(Mockito.any())).thenReturn(buildCreatAccountDataSyncTaskOutput());
        TaskDo taskDo = buildTaskTransDataSync();
        taskDo.setTaskStatus(TaskStatusEnum.INIT);
        Mockito.when(taskRepository.getByUKTaskTypeNo(Mockito.any(TaskTypeEnum.class), Mockito.anyString())).thenReturn(taskDo);
        Mockito.when(eventRepository.getEventWithBlobsByUniqueKeyEventNo(Mockito.anyString())).thenReturn(buildEventTransDataSync());
        Mockito.when(eventService.insertEvent(Mockito.any(Event.class), Mockito.anyString())).thenReturn(1);
        Mockito.when(sequenceClient.getNormalSeqNum(Mockito.any())).thenReturn(1000L);
        Mockito.when(accountInfoConverter.mappingAccountInfoDo2Bo(Mockito.any())).thenReturn(buildAccountInfoBo());
        Mockito.when(accountBalanceInfoRepository.listByAccountIdStartEndDate(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(buildAccountBalanceInfoDoPage());

        QueryAccountDataOutput<AccountBalanceInfoBo> accountDataOutput = accountDataService.getBalanceInfo(queryAccountDataInput);

        Assert.assertTrue(accountDataOutput.getDataPageInfo() != null);
    }

    @Test
    public void testGetBalanceInfoRefreshBalanceInfo() {
        QueryAccountDataInput queryAccountDataInput = buildGetCurrentBalanceInfoInput();

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("test-001");

        Mockito.when(accountInfoRepository.getByUKAccountTypeNo(Mockito.any(AccountTypeV2Enum.class), Mockito.anyString(), Mockito.anyString())).thenReturn(null);
        Mockito.when(accountInfoRepository.insertSelective(Mockito.any(AccountInfoDo.class))).thenReturn(1);
        Mockito.when(accountDataServiceImpl.creatAccountDataSyncTask(Mockito.any())).thenReturn(buildCreatAccountDataSyncTaskOutput());
        Mockito.when(taskRepository.getByUKTaskTypeNo(Mockito.any(TaskTypeEnum.class), Mockito.anyString())).thenReturn(buildTaskTransDataSync());
        Mockito.when(eventRepository.getEventWithBlobsByUniqueKeyEventNo(Mockito.anyString())).thenReturn(buildEventTransDataSync());
        Mockito.when(eventService.insertEvent(Mockito.any(Event.class), Mockito.anyString())).thenReturn(1);
        Mockito.when(sequenceClient.getNormalSeqNum(Mockito.any())).thenReturn(1000L);
        Mockito.when(accountInfoConverter.mappingAccountInfoDo2Bo(Mockito.any())).thenReturn(buildAccountInfoBo());
        Mockito.when(accountBalanceInfoRepository.listByAccountIdStartEndDate(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);

        QueryAccountDataOutput<AccountBalanceInfoBo> accountDataOutput = accountDataService.getBalanceInfo(queryAccountDataInput);

        Assert.assertTrue(accountDataOutput.getDataPageInfo() != null);
    }

    @Test
    public void testGetBalanceInfoCreatAccountDataSyncTaskIsFial() {
        QueryAccountDataInput queryAccountDataInput = new QueryAccountDataInput();
        queryAccountDataInput.setAccountType(AccountTypeV2Enum.ACCOUNT_BOOK);
        queryAccountDataInput.setBankType("CMB");
        queryAccountDataInput.setAccountNo("test-001");

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountId("test-001");

        Mockito.when(accountInfoRepository.getByUKAccountTypeNo(Mockito.any(AccountTypeV2Enum.class), Mockito.anyString(), Mockito.anyString())).thenReturn(buildAccountInfoDo());
        Mockito.when(accountDataServiceImpl.creatAccountDataSyncTask(Mockito.any())).thenReturn(buildCreatAccountDataSyncTaskOutput());
        TaskDo taskDo = buildTaskTransDataSync();
        taskDo.setTaskStatus(TaskStatusEnum.SUCCESS);
        Mockito.when(taskRepository.getByUKTaskTypeNo(Mockito.any(TaskTypeEnum.class), Mockito.anyString())).thenReturn(taskDo);
        Mockito.when(eventRepository.getEventWithBlobsByUniqueKeyEventNo(Mockito.anyString())).thenReturn(buildEventTransDataSync());
        Mockito.when(eventService.insertEvent(Mockito.any(Event.class), Mockito.anyString())).thenReturn(1);
        Mockito.when(sequenceClient.getNormalSeqNum(Mockito.any())).thenReturn(1000L);
        Mockito.when(accountInfoConverter.mappingAccountInfoDo2Bo(Mockito.any())).thenReturn(buildAccountInfoBo());
        Mockito.when(accountInfoConverter.mappingAccountInfoBo2Do(Mockito.any())).thenReturn(buildAccountInfoDo());
        Mockito.when(accountBalanceInfoRepository.listByAccountIdStartEndDate(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(buildAccountBalanceInfoDoPage());
        AccountDataSyncConfig accountDataSyncConfig = buildConfigAccountDataSyncConfigDefaultIsNull();
        Mockito.when(paymentConfigs.getAccountDataSyncConfig()).thenReturn(accountDataSyncConfig);

        QueryAccountDataOutput<AccountBalanceInfoBo> accountDataOutput = accountDataService.getBalanceInfo(queryAccountDataInput);

        Assert.assertTrue(accountDataOutput.getDataPageInfo() != null);
    }

    @Test
    public void testGetCurrentBalanceInfo() {
        QueryAccountDataInput queryAccountDataInput = buildGetCurrentBalanceInfoInput();

        AccountDataSyncConfig accountDataSyncConfig = buildConfigAccountDataSyncConfig();
        Mockito.when(paymentConfigs.getAccountDataSyncConfig()).thenReturn(accountDataSyncConfig);
        QueryAccountBalanceInfoPayGwResponse queryAccountBalanceInfoPayGwResponse = buildQueryAccountBalanceInfoPayGwResponse();
        Mockito.when(accountDataSyncPayGwClient.queryBalanceInfo(Mockito.any(QueryAccountBalanceInfoPayGwRequest.class))).thenReturn(queryAccountBalanceInfoPayGwResponse);

        GetCurrentBalanceInfoOutput getCurrentBalanceInfoOutput = accountDataService.getCurrentBalanceInfo(queryAccountDataInput);

        AccountBalanceInfoBo accountBalanceInfoBo = getCurrentBalanceInfoOutput.getAccountBalanceInfoBo();
        Assert.assertTrue(accountBalanceInfoBo.getAccountBalance() > 0);
    }

    @Test
    public void testGetCurrentBalanceInfoUseDefaultConfig() {
        QueryAccountDataInput queryAccountDataInput = buildGetCurrentBalanceInfoInput();

        AccountDataSyncConfig accountDataSyncConfig = buildConfigAccountDataSyncConfigDefault();
        Mockito.when(paymentConfigs.getAccountDataSyncConfig()).thenReturn(accountDataSyncConfig);
        QueryAccountBalanceInfoPayGwResponse queryAccountBalanceInfoPayGwResponse = buildQueryAccountBalanceInfoPayGwResponse();
        Mockito.when(accountDataSyncPayGwClient.queryBalanceInfo(Mockito.any(QueryAccountBalanceInfoPayGwRequest.class))).thenReturn(queryAccountBalanceInfoPayGwResponse);

        GetCurrentBalanceInfoOutput getCurrentBalanceInfoOutput = accountDataService.getCurrentBalanceInfo(queryAccountDataInput);

        AccountBalanceInfoBo accountBalanceInfoBo = getCurrentBalanceInfoOutput.getAccountBalanceInfoBo();
        Assert.assertTrue(accountBalanceInfoBo.getAccountBalance() > 0);
    }

    @Test
    public void testGetCurrentBalanceInfoUseDefaultConfigPyagwFailed() {
        QueryAccountDataInput queryAccountDataInput = buildGetCurrentBalanceInfoInput();

        AccountDataSyncConfig accountDataSyncConfig = buildConfigAccountDataSyncConfigDefault();
        Mockito.when(paymentConfigs.getAccountDataSyncConfig()).thenReturn(accountDataSyncConfig);
        QueryAccountBalanceInfoPayGwResponse queryAccountBalanceInfoPayGwResponse = buildQueryAccountBalanceInfoPayGwResponse();
        queryAccountBalanceInfoPayGwResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
        Mockito.when(accountDataSyncPayGwClient.queryBalanceInfo(Mockito.any(QueryAccountBalanceInfoPayGwRequest.class))).thenReturn(queryAccountBalanceInfoPayGwResponse);

        GetCurrentBalanceInfoOutput getCurrentBalanceInfoOutput = accountDataService.getCurrentBalanceInfo(queryAccountDataInput);

        Assert.assertNull(getCurrentBalanceInfoOutput);
    }

    @Test
    public void testGetCurrentBalanceInfoUseDefaultConfigDetailListIsNull() {
        QueryAccountDataInput queryAccountDataInput = buildGetCurrentBalanceInfoInput();

        AccountDataSyncConfig accountDataSyncConfig = buildConfigAccountDataSyncConfigDefault();
        Mockito.when(paymentConfigs.getAccountDataSyncConfig()).thenReturn(accountDataSyncConfig);
        QueryAccountBalanceInfoPayGwResponse queryAccountBalanceInfoPayGwResponse = buildQueryAccountBalanceInfoPayGwResponse();
        queryAccountBalanceInfoPayGwResponse.setDetailList(null);
        Mockito.when(accountDataSyncPayGwClient.queryBalanceInfo(Mockito.any(QueryAccountBalanceInfoPayGwRequest.class))).thenReturn(queryAccountBalanceInfoPayGwResponse);

        GetCurrentBalanceInfoOutput getCurrentBalanceInfoOutput = accountDataService.getCurrentBalanceInfo(queryAccountDataInput);

        Assert.assertNull(getCurrentBalanceInfoOutput);
    }

    @Test
    public void testGetCurrentBalanceInfoAccountInfo() {
        QueryAccountDataInput queryAccountDataInput = buildGetCurrentBalanceInfoInput();

        AccountDataSyncConfig accountDataSyncConfig = buildConfigAccountDataSyncConfigDefault();
        Mockito.when(paymentConfigs.getAccountDataSyncConfig()).thenReturn(accountDataSyncConfig);
        Mockito.when(accountInfoRepository.getByUKAccountTypeNo(Mockito.any(AccountTypeV2Enum.class), Mockito.anyString(), Mockito.anyString())).thenReturn(buildAccountInfoDo());

        QueryAccountBalanceInfoPayGwResponse queryAccountBalanceInfoPayGwResponse = buildQueryAccountBalanceInfoPayGwResponse();
        queryAccountBalanceInfoPayGwResponse.setDetailList(null);
        Mockito.when(accountDataSyncPayGwClient.queryBalanceInfo(Mockito.any(QueryAccountBalanceInfoPayGwRequest.class))).thenReturn(queryAccountBalanceInfoPayGwResponse);

        GetCurrentBalanceInfoOutput getCurrentBalanceInfoOutput = accountDataService.getCurrentBalanceInfo(queryAccountDataInput);

        Assert.assertNull(getCurrentBalanceInfoOutput);
    }

    private AccountDataSyncConfig buildConfigAccountDataSyncConfigDefault() {
        String jsonString = toJsonString("mockData/account/AccountDataSyncConfigDefault.json");
        return JSONObject.parseObject(jsonString, AccountDataSyncConfig.class);
    }

    private AccountDataSyncConfig buildConfigAccountDataSyncConfigDefaultIsNull() {
        String jsonString = toJsonString("mockData/account/AccountDataSyncConfigDefaultIsNull.json");
        return JSONObject.parseObject(jsonString, AccountDataSyncConfig.class);
    }

    private QueryAccountDataInput buildGetCurrentBalanceInfoInput() {
        String jsonString = toJsonString("mockData/account/GetCurrentBalanceInfoInput.json");
        return JSONObject.parseObject(jsonString, QueryAccountDataInput.class);
    }

    @Test
    public void testExecBalanceDataSync() {
        ExecDataSyncInput execDataSyncInput = buildExecBalanceDataSyncInput();

        QueryAccountBalanceInfoPayGwResponse queryAccountBalanceInfoPayGwResponse = buildQueryAccountBalanceInfoPayGwResponse();
        Mockito.when(accountDataSyncPayGwClient.queryBalanceInfo(Mockito.any(QueryAccountBalanceInfoPayGwRequest.class))).thenReturn(queryAccountBalanceInfoPayGwResponse);

        ExecDataSyncOutput execDataSyncOutput = accountDataService.execBalanceDataSync(execDataSyncInput);

        Assert.assertTrue(TransResultStatus.SUCCESS.equals(execDataSyncOutput.getTransResultStatusEnum()));
    }

    private ExecDataSyncInput buildExecBalanceDataSyncInput() {
        String jsonString = toJsonString("mockData/account/ExecBalanceDataSyncInput.json");
        return JSONObject.parseObject(jsonString, ExecDataSyncInput.class);
    }

    @Test
    public void testExecBalanceDataSyncFileGW() {
        ExecDataSyncInput execDataSyncInput = buildExecBalanceDataSyncInput();
        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = execDataSyncInput.getDataSourceConfig();
        dataSourceConfig.setGetMethod(AccountDataDataGetWayEnum.FILEGW);

        ExecDataSyncOutput execDataSyncOutput = accountDataService.execBalanceDataSync(execDataSyncInput);

        Assert.assertTrue(Objects.isNull(execDataSyncOutput));
    }

    @Test
    public void testExecBalanceDataSyncGetMethodDP() {
        ExecDataSyncInput execDataSyncInput = buildExecBalanceDataSyncInput();
        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = execDataSyncInput.getDataSourceConfig();
        dataSourceConfig.setGetMethod(AccountDataDataGetWayEnum.DP);

        ExecDataSyncOutput execDataSyncOutput = accountDataService.execBalanceDataSync(execDataSyncInput);

        Assert.assertTrue(Objects.isNull(execDataSyncOutput));
    }

    @Test
    public void testExecTransInfoDataSyncPayGW() {
        ExecDataSyncInput execDataSyncInput = buildExecTransInfoDataSyncInputPayGW();

        QueryAccountTransInfoPayGwResponse queryAccountTransInfoPayGwResponse = new QueryAccountTransInfoPayGwResponse();
        queryAccountTransInfoPayGwResponse.setTransResultStatusEnum(TransResultStatus.SUCCESS);
        queryAccountTransInfoPayGwResponse.setDetailList(null);
        QueryAccountTransInfoPayGwResponse.PageInfo pageInfo = new QueryAccountTransInfoPayGwResponse.PageInfo();
        pageInfo.setHasNextPage(false);
        queryAccountTransInfoPayGwResponse.setPageInfo(pageInfo);
        Mockito.when(accountDataSyncPayGwClient.queryAccountTransInfo(Mockito.any(QueryAccountTransInfoPayGwRequest.class))).thenReturn(queryAccountTransInfoPayGwResponse);

        ExecDataSyncOutput execDataSyncOutput = accountDataService.execTransInfoDataSync(execDataSyncInput);

        Assert.assertTrue(TransResultStatus.SUCCESS.equals(execDataSyncOutput.getTransResultStatusEnum()));
    }

    @Test
    public void testExecTransInfoDataSyncDP() {
        ExecDataSyncInput execDataSyncInput = buildExecTransInfoDataSyncInputDP();

        ExecDataPhinTaskOutput execDataPhinTaskOutput = new ExecDataPhinTaskOutput();
        execDataPhinTaskOutput.setDataphinTaskExecuteStatusEnum(DataphinTaskExecuteStatusEnum.FAILED);
        Mockito.when(dataphinTaskService.execDataphinTask(Mockito.any(ExecDataPhinTaskInput.class))).thenReturn(execDataPhinTaskOutput);

        ExecDataSyncOutput execDataSyncOutput = accountDataService.execTransInfoDataSync(execDataSyncInput);

        Assert.assertTrue(TransResultStatus.FAILED.equals(execDataSyncOutput.getTransResultStatusEnum()));
    }

    @Test
    public void testExecTransInfoDataSyncDPTask() {
        ExecDataSyncInput execDataSyncInput = buildExecTransInfoDataSyncInputDP();

        ExecDataPhinTaskOutput execDataPhinTaskOutput = new ExecDataPhinTaskOutput();
        execDataPhinTaskOutput.setDataphinTaskExecuteStatusEnum(DataphinTaskExecuteStatusEnum.SUCCESS);
        execDataPhinTaskOutput.setResult("[[\"transactionserialnumber\",\"bankserialnumber\",\"loantype\",\"incurredamount\",\"accountbalance\",\"purpose\",\"digest\",\"oppositeaccount\",\"oppositename\",\"oppositeopeningbank\",\"valuedateymd\",\"transactioncode\",\"checkcode\",\"vouchercode\",\"bookingdateymd\"],[\"coupon_refund-20240116-1003707557\",\"coupon_refund-20240116-1003707557\",\"BORROW\",\"2818076\",\"\\\\N\",\"coupon_refund\",\"coupon_refund\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"2024-01-16\"],[\"repay_refund-20240116-1003707557\",\"repay_refund-20240116-1003707557\",\"BORROW\",\"4981230\",\"\\\\N\",\"repay_refund\",\"repay_refund\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"2024-01-16\"],[\"COMPENSATION_REFUND-20240116-1003707557\",\"COMPENSATION_REFUND-20240116-1003707557\",\"BORROW\",\"1148446\",\"\\\\N\",\"COMPENSATION_REFUND\",\"COMPENSATION_REFUND\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"2024-01-16\"],[\"REFUND-20240116-1003707557\",\"REFUND-20240116-1003707557\",\"BORROW\",\"757097\",\"\\\\N\",\"REFUND\",\"REFUND\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"\\\\N\",\"2024-01-16\"]]");
        Mockito.when(dataphinTaskService.execDataphinTask(Mockito.any(ExecDataPhinTaskInput.class))).thenReturn(execDataPhinTaskOutput);
        Mockito.doNothing().when(accountTransInfoRepository).insertBatchSelect(Mockito.anyList());

        ExecDataSyncOutput execDataSyncOutput = accountDataService.execTransInfoDataSync(execDataSyncInput);

        Assert.assertTrue(TransResultStatus.SUCCESS.equals(execDataSyncOutput.getTransResultStatusEnum()));
    }

    @Test
    public void testExecTransInfoDataSyncFileGW() {
        ExecDataSyncInput execDataSyncInput = buildExecTransInfoDataSyncInputDP();
        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = execDataSyncInput.getDataSourceConfig();
        dataSourceConfig.setGetMethod(AccountDataDataGetWayEnum.FILEGW);

        ExecDataSyncOutput execDataSyncOutput = accountDataService.execTransInfoDataSync(execDataSyncInput);

        Assert.assertTrue(Objects.isNull(execDataSyncOutput));
    }

    @Test
    public void testMapDPData2AccountTransInfoDo() throws Exception {
        // Given
        String json = "[\"123456789\",\"银行流水号\",\"LOAN\",\"1000\",\"10000\",\"用途\",\"摘要\",\"对方账号\",\"对方户名\",\"对方开户行\",\"2021-01-01\",\"交易代码\",\"对账码\",\"凭证编号\",\"2021-01-02\",\"2021-01-03\"]";
        JSONArray dpResult = JSONArray.parseArray(json);
        AccountInfoDo accountInfoDoDB = new AccountInfoDo();
        accountInfoDoDB.setAccountId("accountId");
        Date bizDate = new Date();

        // When
        Method method = AccountDataServiceImpl.class.getDeclaredMethod("mapDPData2AccountTransInfoDo", JSONArray.class, AccountInfoDo.class, Date.class);
        method.setAccessible(true);
        AccountTransInfoDo result = (AccountTransInfoDo) method.invoke(accountDataService, dpResult, accountInfoDoDB, bizDate);

        // Then
        Assert.assertNotNull(result);
        Assert.assertEquals("123456789", result.getTransactionSerialNumber());
        Assert.assertEquals("银行流水号", result.getBankSerialNumber());
        Assert.assertEquals(LoanTypeEnum.LOAN, result.getLoanType());
        Assert.assertEquals(1000L, result.getIncurredAmount().longValue());
        Assert.assertEquals(10000L, result.getAccountBalance().longValue());
        Assert.assertEquals("用途", result.getPurpose());
        Assert.assertEquals("摘要", result.getDigest());
        Assert.assertEquals("对方账号", result.getOppositeAccount());
        Assert.assertEquals("对方户名", result.getOppositeName());
        Assert.assertEquals("对方开户行", result.getOppositeOpeningBank());
        Assert.assertEquals(DateUtils.parseDate("2021-01-01", "yyyy-MM-dd"), result.getValueDate());
        Assert.assertEquals("交易代码", result.getTransactionCode());
        Assert.assertEquals("对账码", result.getCheckCode());
        Assert.assertEquals("凭证编号", result.getVoucherCode());
        Assert.assertEquals(DateUtils.parseDate("2021-01-02", "yyyy-MM-dd"), result.getBookingDate());
        Assert.assertEquals(DateUtils.parseDate("2021-01-03", "yyyy-MM-dd"), result.getBankTransactionDate());
        Assert.assertEquals("CNY", result.getCurrency().getCode());
    }

    private ExecDataSyncInput buildExecTransInfoDataSyncInputDP() {
        String jsonString = toJsonString("mockData/account/ExecTransInfoDataSyncInputDP.json");
        return JSONObject.parseObject(jsonString, ExecDataSyncInput.class);
    }

    private ExecDataSyncInput buildExecTransInfoDataSyncInputPayGW() {
        String jsonString = toJsonString("mockData/account/ExecTransInfoDataSyncInputPayGw.json");
        return JSONObject.parseObject(jsonString, ExecDataSyncInput.class);
    }
}