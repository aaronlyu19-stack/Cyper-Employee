package cn.caijiajia.payment.service.account.impl;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.payment.client.feign.filegw.IQueryBalanceFileGwClient;
import cn.caijiajia.payment.client.feign.filegw.IQueryTransInfoFileGwClient;
import cn.caijiajia.payment.client.feign.paygw.IAccountDataSyncPayGwClient;
import cn.caijiajia.payment.client.wrapper.filegw.AccountTransInfoFileDownloadRequest;
import cn.caijiajia.payment.client.wrapper.filegw.AccountTransInfoFileDownloadResponse;
import cn.caijiajia.payment.client.wrapper.filegw.HisBalanceFileDownloadDataRequest;
import cn.caijiajia.payment.client.wrapper.filegw.HisBalanceFileDownloadDataResponse;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountBalanceInfoPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountBalanceInfoPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountElectronicBillInfoPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountElectronicBillInfoPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountTransInfoPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountTransInfoPayGwResponse;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.AccountDataSyncConfig;
import cn.caijiajia.payment.common.constant.CommonConst;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.AccountDataDataGetWayEnum;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.common.enums.DataphinTaskExecuteStatusEnum;
import cn.caijiajia.payment.common.enums.LoanTypeEnum;
import cn.caijiajia.payment.common.enums.TaskStatusEnum;
import cn.caijiajia.payment.common.enums.TaskTypeEnum;
import cn.caijiajia.payment.common.resp.CommonResp;
import cn.caijiajia.payment.common.resp.PageInfoResp;
import cn.caijiajia.payment.common.resp.account.ElectronicBillInnerPathInfoResp;
import cn.caijiajia.payment.domain.bo.account.AccountBalanceInfoBo;
import cn.caijiajia.payment.domain.bo.account.AccountElectronicBillInfoBo;
import cn.caijiajia.payment.domain.bo.account.AccountInfoBo;
import cn.caijiajia.payment.domain.bo.account.AccountTransInfoBo;
import cn.caijiajia.payment.domain.bo.account.CreatAccountDataSyncTaskInput;
import cn.caijiajia.payment.domain.bo.account.CreatAccountDataSyncTaskOutput;
import cn.caijiajia.payment.domain.bo.account.ExecDataSyncInput;
import cn.caijiajia.payment.domain.bo.account.ExecDataSyncOutput;
import cn.caijiajia.payment.domain.bo.account.GetCurrentBalanceInfoOutput;
import cn.caijiajia.payment.domain.bo.account.GetDataSourceInfoInput;
import cn.caijiajia.payment.domain.bo.account.GetDataSourceInfoOutput;
import cn.caijiajia.payment.domain.bo.account.QueryAccountDataInput;
import cn.caijiajia.payment.domain.bo.account.QueryAccountDataOutput;
import cn.caijiajia.payment.domain.bo.account.converter.AccountInfoConverter;
import cn.caijiajia.payment.domain.bo.common.dataphin.ExecDataPhinTaskInput;
import cn.caijiajia.payment.domain.bo.common.dataphin.ExecDataPhinTaskOutput;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.QueryAccountBalanceInfoEventInput;
import cn.caijiajia.payment.domain.bo.common.event.QueryAccountElectronicBillInfoEventInput;
import cn.caijiajia.payment.domain.bo.common.event.QueryAccountTransInfoEventInput;
import cn.caijiajia.payment.domain.dto.account.AccountBalanceInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountElectronicBillInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountTransInfoDo;
import cn.caijiajia.payment.domain.dto.account.TaskDo;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.manager.master.IAccountBalanceInfoRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountElectronicBillInfoRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountTransInfoRepository;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.ITaskRepository;
import cn.caijiajia.payment.service.account.AccountInfoService;
import cn.caijiajia.payment.service.account.IAccountDataService;
import cn.caijiajia.payment.service.common.dataphin.IDataphinTaskService;
import cn.caijiajia.payment.service.common.event.IEventService;
import cn.caijiajia.payment.service.common.event.impl.QueryAccountBalanceInfoHandler;
import cn.caijiajia.payment.service.common.event.impl.QueryAccountElectronicBillInfoHandler;
import cn.caijiajia.payment.service.common.event.impl.QueryAccountTransInfoHandler;
import cn.caijiajia.payment.service.util.AccountDataUtils;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.tradecommon.tradeutil.Args;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * 账户交易信息同步服务
 */
@Slf4j
@Service
public class AccountDataServiceImpl implements IAccountDataService {

    private static final String FILEGW_SUCCESS_CODE = "2000";


    @Autowired
    private AccountInfoService accountInfoService;

    @Autowired
    private ITaskRepository taskRepository;

    @Autowired
    private IAccountTransInfoRepository accountTransInfoRepository;

    @Autowired
    private IAccountElectronicBillInfoRepository accountElectronicBillInfoRepository;

    @Autowired
    private IAccountBalanceInfoRepository accountBalanceInfoRepository;

    @Autowired
    private AccountInfoConverter accountInfoConverter;

    @Autowired
    private IEventService eventService;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private IAccountDataSyncPayGwClient accountDataSyncPayGwClient;

    @Autowired
    private IDataphinTaskService dataphinTaskService;

    @Autowired
    private IQueryBalanceFileGwClient queryBalanceFileGwClient;

    /**
     * 查询交易明细信息
     */
    @Autowired
    private IQueryTransInfoFileGwClient queryTransInfoFileGwClient;

    @Autowired
    private OssService ossService;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;


    @Override
    public QueryAccountDataOutput<AccountTransInfoBo> getTransInfoDetail(QueryAccountDataInput queryAccountDataInput) {
        // 刷新账户信息
        AccountInfoDo accountInfoDo = accountInfoService.refreshAccountInfo(queryAccountDataInput);

        // 创建数据同步任务
        CreatAccountDataSyncTaskInput creatAccountDataSyncTaskInput = CreatAccountDataSyncTaskInput.creatAccountDataSyncTaskInput(accountInfoConverter.mappingAccountInfoDo2Bo(accountInfoDo), queryAccountDataInput.getStartTime(), queryAccountDataInput.getEndTime(), TaskTypeEnum.ACCOUNT_TRANS_INFO_SYNC, false);
        CreatAccountDataSyncTaskOutput creatAccountDataSyncTaskOutput = creatAccountDataSyncTask(creatAccountDataSyncTaskInput);

        // 查询表数据
        String accountId = accountInfoDo.getAccountId();
        PageInfo<AccountTransInfoDo> accountTransInfoDoPageInfo = accountTransInfoRepository.listByAccountIdStartEndDate(accountId, queryAccountDataInput.getStartTime(), queryAccountDataInput.getEndTime(), queryAccountDataInput.getCurrentPage(), queryAccountDataInput.getPageSize(), "bank_transaction_date desc, id ", "asc", queryAccountDataInput.getLoanType());

        return buildQueryAccountDataOutput(accountInfoDo, creatAccountDataSyncTaskOutput, accountTransInfoDoPageInfo);
    }

    @Override
    public QueryAccountDataOutput<AccountElectronicBillInfoBo> getElectronicBillInfo(QueryAccountDataInput queryAccountDataInput) {
        // 刷新账户信息
        AccountInfoDo accountInfoDo = accountInfoService.refreshAccountInfo(queryAccountDataInput);

        // 创建数据同步任务
        CreatAccountDataSyncTaskInput creatAccountDataSyncTaskInput = CreatAccountDataSyncTaskInput.creatAccountDataSyncTaskInput(accountInfoConverter.mappingAccountInfoDo2Bo(accountInfoDo), queryAccountDataInput.getStartTime(), queryAccountDataInput.getEndTime(), TaskTypeEnum.ACCOUNT_ELECTRONIC_BILL_INFO_SYNC, false);
        CreatAccountDataSyncTaskOutput creatAccountDataSyncTaskOutput = creatAccountDataSyncTask(creatAccountDataSyncTaskInput);

        // 查询表数据
        String accountId = accountInfoDo.getAccountId();
        PageInfo<AccountElectronicBillInfoDo> accountElectronicBillInfoDoPageInfo = accountElectronicBillInfoRepository.listByAccountIdStartEndDate(accountId, queryAccountDataInput.getStartTime(), queryAccountDataInput.getEndTime(), queryAccountDataInput.getCurrentPage(), queryAccountDataInput.getPageSize(), null, null, queryAccountDataInput.getLoanType());

        return buildQueryAccountElectronicBillOutput(accountInfoDo, creatAccountDataSyncTaskOutput, accountElectronicBillInfoDoPageInfo);
    }

    @Override
    public CommonResp<ElectronicBillInnerPathInfoResp> getElectronicBillInnerPathInfo(QueryAccountDataInput input) {
        PageInfo<AccountElectronicBillInfoDo> pageInfo;
        if (input.getAccountType() != null && input.getAccountNo() != null) {
            List<AccountInfoDo> accountInfos = accountInfoService.listAccountInfo(input);
            List<String> accountIds = accountInfos.parallelStream().map(AccountInfoDo::getAccountId).collect(Collectors.toList());
            pageInfo = accountElectronicBillInfoRepository.listByAccountIdStartEndDate(
                    accountIds, input.getStartTime(), input.getEndTime(), input.getCurrentPage(), input.getPageSize());
        } else {
            String itemNo = input.getItemNo();
            Args.notNull(itemNo, "使用单号查询时 itemNo 不能为空");
            pageInfo = accountElectronicBillInfoRepository.listByItemNoStartEndDate(
                    itemNo, input.getStartTime(), input.getEndTime(), input.getCurrentPage(), input.getPageSize());
        }

        List<ElectronicBillInnerPathInfoResp> pathInfoResps = pageInfo.getList()
                .parallelStream()
                .map(this::convertElectronicBillInnerPathInfoResp)
                .collect(Collectors.toList());

        CommonResp<ElectronicBillInnerPathInfoResp> commonResp = new CommonResp<>();
        commonResp.setPageInfoResp(convertPageInfoResp(pageInfo));
        commonResp.setDataList(pathInfoResps);
        return commonResp;
    }

    private ElectronicBillInnerPathInfoResp convertElectronicBillInnerPathInfoResp(AccountElectronicBillInfoDo e) {
        ElectronicBillInnerPathInfoResp pathInfo = new ElectronicBillInnerPathInfoResp();
        pathInfo.setPrintInstanceNumber(e.getPrintInstanceNumber());
        pathInfo.setBankTransactionDate(e.getTransactionDate());
        pathInfo.setIncurredAmount(e.getTransactionAmount());
        pathInfo.setPurpose(e.getPurpose());
        pathInfo.setSettleBusinessReferenceCode(e.getSettleBusinessReferenceCode());

        AccountElectronicBillInfoDo.ExtJson extJson = e.fetchExtend();
        pathInfo.setInnerBucket(extJson.getInnerBucket());
        pathInfo.setInnerFilePath(extJson.getInnerFilePath());
        return pathInfo;
    }

    private <T> PageInfoResp convertPageInfoResp(PageInfo<T> pageInfo) {
        PageInfoResp pageInfoResp = new PageInfoResp();
        pageInfoResp.setCurrentPage(pageInfo.getPageNum());
        pageInfoResp.setPages(pageInfo.getPages());
        pageInfoResp.setPageSize(pageInfo.getPageSize());
        pageInfoResp.setTotal(pageInfo.getTotal());
        pageInfoResp.setHasNextPage(pageInfo.isHasNextPage());
        return pageInfoResp;
    }

    @Override
    public QueryAccountDataOutput<AccountBalanceInfoBo> getBalanceInfo(QueryAccountDataInput queryAccountDataInput) {
        // 刷新账户信息
        AccountInfoDo accountInfoDo = accountInfoService.refreshAccountInfo(queryAccountDataInput);

        // 创建数据同步任务
        CreatAccountDataSyncTaskInput creatAccountDataSyncTaskInput = CreatAccountDataSyncTaskInput.creatAccountDataSyncTaskInput(accountInfoConverter.mappingAccountInfoDo2Bo(accountInfoDo), queryAccountDataInput.getStartTime(), queryAccountDataInput.getEndTime(), TaskTypeEnum.ACCOUNT_BALANCE_INFO_SYNC, false);
        CreatAccountDataSyncTaskOutput creatAccountDataSyncTaskOutput = creatAccountDataSyncTask(creatAccountDataSyncTaskInput);

        // 查询表数据
        String accountId = accountInfoDo.getAccountId();
        PageInfo<AccountBalanceInfoDo> accountBalanceInfoDoPageInfo = accountBalanceInfoRepository.listByAccountIdStartEndDate(accountId, queryAccountDataInput.getStartTime(), queryAccountDataInput.getEndTime(), queryAccountDataInput.getCurrentPage(), queryAccountDataInput.getPageSize(), null, null);
        accountBalanceInfoDoPageInfo = refreshAccountBalanceInfoDo(accountInfoDo, creatAccountDataSyncTaskOutput, accountBalanceInfoDoPageInfo, queryAccountDataInput.getStartTime(), queryAccountDataInput.getEndTime());

        return buildQueryAccountBalanceInfoOutput(accountInfoDo, creatAccountDataSyncTaskOutput, accountBalanceInfoDoPageInfo);
    }

    private PageInfo<AccountBalanceInfoDo> refreshAccountBalanceInfoDo(AccountInfoDo accountInfoDo, CreatAccountDataSyncTaskOutput creatAccountDataSyncTaskOutput, PageInfo<AccountBalanceInfoDo> accountBalanceInfoDoPageInfo, Date startDate, Date endDate) {

        List<AccountBalanceInfoDo> accountBalanceInfoDoList = accountBalanceInfoDoPageInfo == null || CollectionUtils.isEmpty(accountBalanceInfoDoPageInfo.getList()) ? Lists.newArrayList() : accountBalanceInfoDoPageInfo.getList();
        // <交易日, 余额信息>
        Map<Date, AccountBalanceInfoDo> bankTransDateAccountBalanceInfoMap = accountBalanceInfoDoList.stream().collect(Collectors.toMap(AccountBalanceInfoDo::getBankTransactionDate, o -> o));
        while (startDate.before(endDate) || DateUtils.isSameDay(startDate, endDate)) {
            if (!bankTransDateAccountBalanceInfoMap.containsKey(startDate)) {
                // 对应日期对应余额信息不存在时 查询小于 startDate 的余额信息当做当前余额信息
                PageInfo<AccountBalanceInfoDo> accountBalanceInfoDoPageInfoLessStartDate = accountBalanceInfoRepository.listByAccountIdStartEndDate(accountInfoDo.getAccountId(), null, startDate, 1, 1, null, null);
                AccountBalanceInfoDo startDateAccountBalanceInfo = accountBalanceInfoDoPageInfoLessStartDate != null && !CollectionUtils.isEmpty(accountBalanceInfoDoPageInfoLessStartDate.getList()) ? accountBalanceInfoDoPageInfoLessStartDate.getList().get(0) : null;
                if (startDateAccountBalanceInfo != null) {
                    startDateAccountBalanceInfo.setBankTransactionDate(startDate);
                    accountBalanceInfoDoList.add(startDateAccountBalanceInfo);
                }
            }

            startDate = DateUtils.addDays(startDate, 1);
        }

        if (accountBalanceInfoDoPageInfo == null) {
            accountBalanceInfoDoPageInfo = new PageInfo<>(accountBalanceInfoDoList);
        }
        accountBalanceInfoDoPageInfo.setList(accountBalanceInfoDoList);
        return accountBalanceInfoDoPageInfo;
    }
    @Override
    public GetCurrentBalanceInfoOutput getCurrentBalanceInfo(QueryAccountDataInput queryAccountDataInput) {
        // 刷新账户信息
        AccountInfoDo accountInfoDo = accountInfoService.refreshAccountInfo(queryAccountDataInput);

        AccountDataSyncConfig accountDataSyncConfig = paymentConfigs.getAccountDataSyncConfig();
        AccountDataSyncConfig.OuterDataSourceConfig outerDataSourceConfig = AccountDataSyncConfig.getOuterDataSourceConfig(accountDataSyncConfig, accountInfoDo.getAccountType(), TaskTypeEnum.ACCOUNT_BALANCE_INFO_SYNC_CURRENT);
        if (Objects.isNull(outerDataSourceConfig)) {
            return null;
        }

        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = outerDataSourceConfig.getOuterDataSourceConfigMap().get(accountInfoDo.getBankType());
        dataSourceConfig = Objects.isNull(dataSourceConfig) ? outerDataSourceConfig.getOuterDataSourceConfigMap().get(AccountDataSyncConfig.ACCOUNT_DATA_SOURCE_DEFAULT_CONFIG) : dataSourceConfig;
        if (Objects.isNull(dataSourceConfig) || !AccountDataDataGetWayEnum.PAYGW.equals(dataSourceConfig.getGetMethod())) {
            return null;
        }

        ExecDataSyncInput execDataSyncInput = ExecDataSyncInput.builder()
                .bizDate(new Date())
                .dataSourceConfig(dataSourceConfig)
                .build();
        QueryAccountBalanceInfoPayGwRequest queryAccountBalanceInfoPayGwRequest = buildPayGWBalanceReqForm(execDataSyncInput, accountInfoDo, 0, 1000);

        QueryAccountBalanceInfoPayGwResponse queryAccountElectronicBillInfoPayGwResponse = accountDataSyncPayGwClient.queryBalanceInfo(queryAccountBalanceInfoPayGwRequest);
        TransResultStatus transResultStatusEnum = queryAccountElectronicBillInfoPayGwResponse.getTransResultStatusEnum();
        if (TransResultStatus.SUCCESS.equals(transResultStatusEnum) && !CollectionUtils.isEmpty(queryAccountElectronicBillInfoPayGwResponse.getDetailList())) {
            List<QueryAccountBalanceInfoPayGwResponse.TransactionInfo> detailList = queryAccountElectronicBillInfoPayGwResponse.getDetailList();
            QueryAccountBalanceInfoPayGwResponse.TransactionInfo transactionInfo = detailList.get(0);
            AccountBalanceInfoBo accountBalanceInfoBo = map2AccountBalanceInfoBo(transactionInfo);
            AccountInfoBo accountInfoBo = accountInfoConverter.mappingAccountInfoDo2Bo(accountInfoDo);
            GetCurrentBalanceInfoOutput getCurrentBalanceInfoOutput = GetCurrentBalanceInfoOutput.builder()
                    .accountInfoBo(accountInfoBo)
                    .accountBalanceInfoBo(accountBalanceInfoBo)
                    .build();
            return getCurrentBalanceInfoOutput;
        }

        // 同步查询失败时，返回最近一日余额
        String accountId = accountInfoDo.getAccountId();
        PageInfo<AccountBalanceInfoDo> accountBalanceInfoDoPageInfo = accountBalanceInfoRepository.listByAccountIdStartEndDate(accountId, null, queryAccountDataInput.getEndTime(), queryAccountDataInput.getCurrentPage(), queryAccountDataInput.getPageSize(), null, null);
        if (accountBalanceInfoDoPageInfo == null || CollectionUtils.isEmpty(accountBalanceInfoDoPageInfo.getList())) {
            return null;
        }
        List<AccountBalanceInfoDo> accountBalanceInfoDoList = accountBalanceInfoDoPageInfo.getList();
        AccountBalanceInfoBo accountBalanceInfoBo = accountInfoConverter.mappingAccountBalanceInfoDo2Bo(accountBalanceInfoDoList.get(0));
        accountBalanceInfoBo.setBankTransactionDate(queryAccountDataInput.getEndTime());
        AccountInfoBo accountInfoBo = accountInfoConverter.mappingAccountInfoDo2Bo(accountInfoDo);
        GetCurrentBalanceInfoOutput getCurrentBalanceInfoOutput = GetCurrentBalanceInfoOutput.builder()
                .accountInfoBo(accountInfoBo)
                .accountBalanceInfoBo(accountBalanceInfoBo)
                .build();
        return getCurrentBalanceInfoOutput;
    }

    /**
     * 创建数据同步任务
     *
     * @param creatAccountDataSyncTaskInput
     * @return
     */
    @Override
    public CreatAccountDataSyncTaskOutput creatAccountDataSyncTask(CreatAccountDataSyncTaskInput creatAccountDataSyncTaskInput) {
        AccountInfoBo accountInfoBo = creatAccountDataSyncTaskInput.getAccountInfoBo();

        // http 推送账户数据的方式，不生成 task
        Boolean isHttpInAccount = isHttpInAccount(creatAccountDataSyncTaskInput);
        if (isHttpInAccount) {
            log.info("账户 {} 由 http 推送账户数据的方式，不生成 task", accountInfoBo.getAccountId());
            return CreatAccountDataSyncTaskOutput.builder().taskStatusEnum(TaskStatusEnum.SUCCESS).build();
        }

        Date nowDate = new Date();
        Date yesterday = DateUtils.addDays(nowDate, -1);
        Date startTime = Objects.isNull(creatAccountDataSyncTaskInput.getStartTime()) ? yesterday : creatAccountDataSyncTaskInput.getStartTime();
        Date endTime = Objects.isNull(creatAccountDataSyncTaskInput.getEndTime()) ? yesterday : creatAccountDataSyncTaskInput.getEndTime();

        String accountId = accountInfoBo.getAccountId();
        Map<String, String> merchDateTaskNoMap = getStartEndDateAllTaskNo(accountId, startTime, endTime);

        List<TaskStatusEnum> taskStatusEnumList = merchDateTaskNoMap.entrySet().stream()
                .map(merchDateTaskEntry -> {
                    String taskNo = merchDateTaskEntry.getValue();
                    String merchDateYMD = merchDateTaskEntry.getKey();

                    return executeAccountTransInfoSyncTask(accountInfoBo, creatAccountDataSyncTaskInput.getTaskTypeEnum(), taskNo, accountId, merchDateYMD, creatAccountDataSyncTaskInput.getTaskExeCountLimit(), creatAccountDataSyncTaskInput.isReSyncDataFlag());
                })
                .collect(Collectors.toList());

        TaskStatusEnum taskStatusEnum = TaskStatusEnum.HANDING;
        if (taskStatusEnumList.stream().allMatch(TaskStatusEnum::isFinal)) {
            if (taskStatusEnumList.stream().allMatch(TaskStatusEnum.SUCCESS::equals)) {
                taskStatusEnum = TaskStatusEnum.SUCCESS;
            } else {
                taskStatusEnum = TaskStatusEnum.FAILED;
            }
        }

        CreatAccountDataSyncTaskOutput creatAccountDataSyncTaskOutput = CreatAccountDataSyncTaskOutput.builder()
                .taskStatusEnum(taskStatusEnum)
                .build();
        return creatAccountDataSyncTaskOutput;
    }

    /**
     * 根据账户和配置判定是否账户数据使用 http 推送方式
     *
     * @param input 创建任务输入参数
     * @return 是：true，否：false
     */
    private Boolean isHttpInAccount(CreatAccountDataSyncTaskInput input) {
        AccountInfoBo accountInfoBo = input.getAccountInfoBo();

        AccountDataSyncConfig accountDataSyncConfig = paymentConfigs.getAccountDataSyncConfig();
        AccountDataSyncConfig.OuterDataSourceConfig outerDataSourceConfig = AccountDataSyncConfig.getOuterDataSourceConfig(
                accountDataSyncConfig, accountInfoBo.getAccountTypeV2Enum(), input.getTaskTypeEnum());

        return Optional.ofNullable(outerDataSourceConfig)
                .map(AccountDataSyncConfig.OuterDataSourceConfig::getOuterDataSourceConfigMap)
                .map(e -> e.get(accountInfoBo.getBankType()))
                .map(AccountDataSyncConfig.DataSourceConfig::getGetMethod)
                .map(AccountDataDataGetWayEnum.HTTP_IN::equals)
                .orElse(false);
    }

    @Override
    public GetDataSourceInfoOutput getDataSourceInfo(GetDataSourceInfoInput getDataSourceInfoInput) {
        /**
         * 回执单：外部数据源
         * 余额：外部数据源
         * 交易：
         *     支付渠道-bankType 判断内外部数据源
         *     银行账户-account_no 判断内外部数据源，内部数据源：account_no 固定，其余外部数据源
         *     账簿-内部数据源
         *     电子账户-bankType 判断内外部数据源
         */
        TaskTypeEnum taskTypeEnum = getDataSourceInfoInput.getTaskTypeEnum();
        AccountInfoDo accountInfoDo = getDataSourceInfoInput.getAccountInfoDo();

        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = getDataSourceConfig(accountInfoDo, taskTypeEnum);

        GetDataSourceInfoOutput getDataSourceInfoOutput = GetDataSourceInfoOutput.builder()
                .dataSourceConfig(dataSourceConfig)
                .build();

        return getDataSourceInfoOutput;
    }

    @Override
    public ExecDataSyncOutput execBalanceDataSync(ExecDataSyncInput execDataSyncInput) {
        AccountInfoDo accountInfoDoDB = execDataSyncInput.getAccountInfoDo();
        TaskDo taskDoDB = execDataSyncInput.getTaskDo();

        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = execDataSyncInput.getDataSourceConfig();
        AccountDataDataGetWayEnum getMethod = dataSourceConfig.getGetMethod();

        long startTimeMillis = System.currentTimeMillis();
        if (AccountDataDataGetWayEnum.PAYGW.equals(getMethod)) {
            return execPayGWBalanceDataSync(execDataSyncInput, accountInfoDoDB, taskDoDB);
        } else if (AccountDataDataGetWayEnum.FILEGW.equals(getMethod)) {
            return execQueryBalanceFileGWDataSync(execDataSyncInput, accountInfoDoDB, taskDoDB);
        }
        long endTimeMillis = System.currentTimeMillis();
        log.info("QueryAccountBalanceInfoHandler execTransInfoDataSync end taskNo={}, getMethod={}, executionTime={}", taskDoDB.getTaskNo(), getMethod, endTimeMillis - startTimeMillis);

        return null;
    }

    @Override
    public ExecDataSyncOutput execTransInfoDataSync(ExecDataSyncInput execDataSyncInput) {
        AccountInfoDo accountInfoDoDB = execDataSyncInput.getAccountInfoDo();
        TaskDo taskDoDB = execDataSyncInput.getTaskDo();

        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = execDataSyncInput.getDataSourceConfig();
        AccountDataDataGetWayEnum getMethod = dataSourceConfig.getGetMethod();

        long startTimeMillis = System.currentTimeMillis();
        if (AccountDataDataGetWayEnum.DP.equals(getMethod)) {
            return execDPDataSync(execDataSyncInput, accountInfoDoDB, taskDoDB);
        } else if (AccountDataDataGetWayEnum.PAYGW.equals(getMethod)) {
            return execPayGWTransInfoDataSync(execDataSyncInput, accountInfoDoDB, taskDoDB);
        } else if (AccountDataDataGetWayEnum.FILEGW.equals(getMethod)) {
            return execFileGWDataSync(execDataSyncInput, accountInfoDoDB, taskDoDB);
        }
        long endTimeMillis = System.currentTimeMillis();
        log.info("QueryAccountTransInfoHandler execTransInfoDataSync end taskNo={}, getMethod={}, executionTime={}", taskDoDB.getTaskNo(), getMethod, endTimeMillis - startTimeMillis);

        return null;
    }

    @Override
    public ExecDataSyncOutput execElectronicBillDataSync(ExecDataSyncInput execDataSyncInput) {
        AccountInfoDo accountInfoDoDB = execDataSyncInput.getAccountInfoDo();
        TaskDo taskDoDB = execDataSyncInput.getTaskDo();

        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = execDataSyncInput.getDataSourceConfig();

        return execPayGWElectronicBillDataSync(execDataSyncInput, accountInfoDoDB, taskDoDB);
    }

    private ExecDataSyncOutput execPayGWElectronicBillDataSync(ExecDataSyncInput execDataSyncInput, AccountInfoDo accountInfoDoDB, TaskDo taskDoDB) {

        boolean hasNextPage = true;
        int currentPage = execDataSyncInput.getCurrentPage();
        int pageSize = execDataSyncInput.getPageSize();
        long startTime = System.currentTimeMillis();
        int loopNum = 0;

        try {
            while (hasNextPage) {
                long execStartTime = System.currentTimeMillis();
                if (execStartTime - startTime > 120000) {
                    // 防止死循环
                    return ExecDataSyncOutput.builder()
                            .currentPage(currentPage)
                            .hasNextPage(true)
                            .msg("执行超时，待重试")
                            .transResultStatusEnum(TransResultStatus.FAILED)
                            .build();
                }

                QueryAccountElectronicBillInfoPayGwRequest queryAccountElectronicBillInfoPayGwRequest = buildPayGWElectronicBillReqForm(execDataSyncInput, accountInfoDoDB, currentPage, pageSize);
                QueryAccountElectronicBillInfoPayGwResponse queryAccountElectronicBillInfoPayGwResponse = accountDataSyncPayGwClient.queryElectronicBillInfo(queryAccountElectronicBillInfoPayGwRequest);

                TransResultStatus transResultStatusEnum = queryAccountElectronicBillInfoPayGwResponse.getTransResultStatusEnum();
                if (TransResultStatus.FAILED.equals(transResultStatusEnum)) {
                    loopNum++;
                    if (loopNum > 3) {
                        return ExecDataSyncOutput.builder()
                                .msg("接口调用失败，等待重试")
                                .transResultStatusEnum(TransResultStatus.FAILED)
                                .build();
                    }
                    Thread.sleep(2000L);
                    continue;
                }
                List<QueryAccountElectronicBillInfoPayGwResponse.TransactionInfo> detailList = queryAccountElectronicBillInfoPayGwResponse.getDetailList();
                if (!CollectionUtils.isEmpty(detailList)) {
                    List<AccountElectronicBillInfoDo> accountElectronicBillInfoDoList = detailList.stream()
                            .map(transactionInfo -> map2AccountElectronicBillInfoDo(accountInfoDoDB, transactionInfo))
                            .collect(Collectors.toList());
                    accountElectronicBillInfoRepository.insertOrUpdateBatchSelect(accountElectronicBillInfoDoList);
                }

                QueryAccountElectronicBillInfoPayGwResponse.PageInfo pageInfoResp = queryAccountElectronicBillInfoPayGwResponse.getPageInfo();
                if (!pageInfoResp.isHasNextPage()) {
                    // 查询完成
                    hasNextPage = false;
                    return ExecDataSyncOutput.builder()
                            .currentPage(currentPage)
                            .hasNextPage(false)
                            .code(queryAccountElectronicBillInfoPayGwResponse.getThirdPartyCode())
                            .msg(queryAccountElectronicBillInfoPayGwResponse.getThirdPartyMessage())
                            .transResultStatusEnum(TransResultStatus.SUCCESS)
                            .build();
                }

                // 下一页
                currentPage += 1;
                if (hasNextPage) {
                    // 防止对下游调用过于频繁
                    Thread.sleep(1000L);
                }
            }
        } catch (Exception e) {
            log.info("execPayGWDataSync error", e);
        }

        return ExecDataSyncOutput.builder()
                .currentPage(currentPage)
                .hasNextPage(true)
                .msg("执行超时，待重试")
                .transResultStatusEnum(TransResultStatus.UNKNOWN)
                .build();
    }

    private AccountElectronicBillInfoDo map2AccountElectronicBillInfoDo(AccountInfoDo accountInfoDo, QueryAccountElectronicBillInfoPayGwResponse.TransactionInfo transactionInfo) {
        AccountElectronicBillInfoDo accountElectronicBillInfoDo = new AccountElectronicBillInfoDo();
        accountElectronicBillInfoDo.setAccountId(accountInfoDo.getAccountId());
        accountElectronicBillInfoDo.setTransactionDate(transactionInfo.getTransactionDate());
        accountElectronicBillInfoDo.setBankSerialNumber(transactionInfo.getBankSerialNumber());
        LoanTypeEnum loanTypeEnum = LoanTypeEnum.valueOf(transactionInfo.getLoanType());
        accountElectronicBillInfoDo.setLoanType(loanTypeEnum);
        accountElectronicBillInfoDo.setTransactionAmount(transactionInfo.getTransactionAmount());
        accountElectronicBillInfoDo.setPurpose(transactionInfo.getPurpose());
        accountElectronicBillInfoDo.setDigest(transactionInfo.getDigest());
        accountElectronicBillInfoDo.setOppositeAccount(transactionInfo.getOppositeAccount());
        accountElectronicBillInfoDo.setOppositeName(transactionInfo.getOppositeName());
        accountElectronicBillInfoDo.setOppositeOpeningBank(transactionInfo.getOppositeOpeningBank());
        accountElectronicBillInfoDo.setCheckCode(transactionInfo.getCheckCode());
        accountElectronicBillInfoDo.setSettleBusinessReferenceCode(transactionInfo.getSettleBusinessReferenceCode());
        accountElectronicBillInfoDo.setPrintInstanceNumber(transactionInfo.getPrintInstanceNumber());
        accountElectronicBillInfoDo.setElectronicBillStatus(transactionInfo.getElectronicBillStatus());
        accountElectronicBillInfoDo.setBucketFileUrl(transactionInfo.getBucketFileUrl());
        accountElectronicBillInfoDo.setBucketFileName(transactionInfo.getBucketFileName());
        accountElectronicBillInfoDo.setCurrency(transactionInfo.getCurrency());
        AccountDataUtils.extractItemNo(transactionInfo.getPurpose()).ifPresent(accountElectronicBillInfoDo::setExt);
        return accountElectronicBillInfoDo;
    }

    private ExecDataSyncOutput execPayGWBalanceDataSync(ExecDataSyncInput execDataSyncInput, AccountInfoDo accountInfoDoDB, TaskDo taskDoDB) {

        boolean hasNextPage = true;
        int currentPage = execDataSyncInput.getCurrentPage();
        int pageSize = execDataSyncInput.getPageSize();
        long startTime = System.currentTimeMillis();
        int loopNum = 0;

        try {
            while (hasNextPage) {
                long execStartTime = System.currentTimeMillis();
                if (execStartTime - startTime > 120000) {
                    // 防止死循环
                    return ExecDataSyncOutput.builder()
                            .currentPage(currentPage)
                            .hasNextPage(true)
                            .msg("执行超时，待重试")
                            .transResultStatusEnum(TransResultStatus.UNKNOWN)
                            .build();
                }

                QueryAccountBalanceInfoPayGwRequest queryAccountBalanceInfoPayGwRequest = buildPayGWBalanceReqForm(execDataSyncInput, accountInfoDoDB, currentPage, pageSize);
                QueryAccountBalanceInfoPayGwResponse queryAccountElectronicBillInfoPayGwResponse = accountDataSyncPayGwClient.queryBalanceInfo(queryAccountBalanceInfoPayGwRequest);

                TransResultStatus transResultStatusEnum = queryAccountElectronicBillInfoPayGwResponse.getTransResultStatusEnum();
                if (TransResultStatus.FAILED.equals(transResultStatusEnum)) {
                    loopNum++;
                    if (loopNum > 3) {
                        return ExecDataSyncOutput.builder()
                                .msg("接口调用失败，等待重试")
                                .transResultStatusEnum(TransResultStatus.FAILED)
                                .build();
                    }

                    Thread.sleep(2000L);
                    continue;
                }
                List<QueryAccountBalanceInfoPayGwResponse.TransactionInfo> detailList = queryAccountElectronicBillInfoPayGwResponse.getDetailList();
                if (!CollectionUtils.isEmpty(detailList)) {
                    List<AccountBalanceInfoDo> accountBalanceInfoDoList = detailList.stream()
                            .map(transactionInfo -> map2AccountBalanceInfoDo(accountInfoDoDB, transactionInfo))
                            .collect(Collectors.toList());
                    accountBalanceInfoRepository.insertOrUpdateBatchSelect(accountBalanceInfoDoList);
                }
                QueryAccountBalanceInfoPayGwResponse.PageInfo pageInfoResp = queryAccountElectronicBillInfoPayGwResponse.getPageInfo();
                if (!pageInfoResp.isHasNextPage()) {
                    // 查询完成
                    return ExecDataSyncOutput.builder()
                            .currentPage(currentPage)
                            .hasNextPage(false)
                            .code(queryAccountElectronicBillInfoPayGwResponse.getThirdPartyCode())
                            .msg(queryAccountElectronicBillInfoPayGwResponse.getThirdPartyMessage())
                            .transResultStatusEnum(TransResultStatus.SUCCESS)
                            .build();
                }

                // 下一页
                currentPage += 1;
                if (hasNextPage) {
                    // 防止对下游调用过于频繁
                    Thread.sleep(1000L);
                }
            }
        } catch (Exception e) {
            log.info("execPayGWDataSync error", e);
        }

        return ExecDataSyncOutput.builder()
                .currentPage(currentPage)
                .hasNextPage(true)
                .msg("执行超时，待重试")
                .transResultStatusEnum(TransResultStatus.UNKNOWN)
                .build();
    }

    private ExecDataSyncOutput execPayGWTransInfoDataSync(ExecDataSyncInput execDataSyncInput, AccountInfoDo accountInfoDoDB, TaskDo taskDoDB) {

        boolean hasNextPage = true;
        int currentPage = execDataSyncInput.getCurrentPage();
        int pageSize = execDataSyncInput.getPageSize();
        long startTime = System.currentTimeMillis();
        int loopNum = 0;

        try {
            while (hasNextPage) {
                long execStartTime = System.currentTimeMillis();
                if (execStartTime - startTime > 120000) {
                    // 防止死循环
                    return ExecDataSyncOutput.builder()
                            .currentPage(currentPage)
                            .hasNextPage(true)
                            .msg("执行超时，待重试")
                            .transResultStatusEnum(TransResultStatus.UNKNOWN)
                            .build();
                }

                QueryAccountTransInfoPayGwRequest queryAccountTransInfoPayGwRequest = buildPayGWTransInfoReqForm(execDataSyncInput, accountInfoDoDB, currentPage, pageSize);
                QueryAccountTransInfoPayGwResponse queryAccountTransInfoPayGwResponse = accountDataSyncPayGwClient.queryAccountTransInfo(queryAccountTransInfoPayGwRequest);

                TransResultStatus transResultStatusEnum = queryAccountTransInfoPayGwResponse.getTransResultStatusEnum();
                if (TransResultStatus.FAILED.equals(transResultStatusEnum)) {
                    loopNum++;
                    if (loopNum > 3) {
                        return ExecDataSyncOutput.builder()
                                .msg("接口调用失败，等待重试")
                                .transResultStatusEnum(TransResultStatus.FAILED)
                                .build();
                    }
                    Thread.sleep(2000L);
                    continue;
                }

                List<QueryAccountTransInfoPayGwResponse.DetailInfo> detailList = queryAccountTransInfoPayGwResponse.getDetailList();
                if (!CollectionUtils.isEmpty(detailList)
                        && !CollectionUtils.isEmpty(detailList.get(0).getTransactionInfoList())) {
                    List<QueryAccountTransInfoPayGwResponse.TransactionInfo> transactionInfoList = detailList.get(0).getTransactionInfoList();
                    List<AccountTransInfoDo> accountTransInfoDoList = transactionInfoList.stream()
                            .map(transactionInfo -> map2AccountTransInfoDo(accountInfoDoDB, transactionInfo))
                            .collect(Collectors.toList());
                    accountTransInfoRepository.insertBatchSelect(accountTransInfoDoList);
                }

                QueryAccountTransInfoPayGwResponse.PageInfo pageInfoResp = queryAccountTransInfoPayGwResponse.getPageInfo();
                if (!pageInfoResp.isHasNextPage()) {
                    // 查询完成
                    hasNextPage = false;
                    return ExecDataSyncOutput.builder()
                            .currentPage(currentPage)
                            .hasNextPage(false)
                            .code(queryAccountTransInfoPayGwResponse.getThirdPartyCode())
                            .msg(queryAccountTransInfoPayGwResponse.getThirdPartyMessage())
                            .transResultStatusEnum(TransResultStatus.SUCCESS)
                            .build();
                }

                // 下一页
                currentPage += 1;
                if (hasNextPage) {
                    // 防止对下游调用过于频繁
                    Thread.sleep(1000L);
                }
            }
        } catch (Exception e) {
            log.info("execPayGWDataSync error", e);
        }

        return ExecDataSyncOutput.builder()
                .currentPage(currentPage)
                .hasNextPage(true)
                .msg("执行超时，待重试")
                .transResultStatusEnum(TransResultStatus.UNKNOWN)
                .build();
    }

    private ExecDataSyncOutput execDPDataSync(ExecDataSyncInput execDataSyncInput, AccountInfoDo accountInfoDoDB, TaskDo taskDoDB) {
        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = execDataSyncInput.getDataSourceConfig();

        TransResultStatus transResultStatusEnum = TransResultStatus.SUCCESS;
        List<AccountDataSyncConfig.DPDataSourceConfig> dpDataSourceConfigList = dataSourceConfig.getDpConfig();
        for (int i = 0; i < dpDataSourceConfigList.size(); i++) {
            try {
                AccountDataSyncConfig.DPDataSourceConfig dpDataSourceConfig = dpDataSourceConfigList.get(i);
                JSONObject executeParamJson = new JSONObject();
                Date bizDate = execDataSyncInput.getBizDate();
                if (Objects.isNull(bizDate)) {
                    bizDate = new Date();
                }
                Date yesterdayDate = DateUtils.addDays(bizDate, -1);
                executeParamJson.put("yesterdayYMD", DateFormatUtils.format(yesterdayDate, "yyyyMMdd"));
                executeParamJson.put("yesterdayY_M_D", DateFormatUtils.format(yesterdayDate, "yyyy-MM-dd"));

                executeParamJson.put("bizdate", DateFormatUtils.format(yesterdayDate, "yyyyMMdd"));
                executeParamJson.put("bizdateYMD", DateFormatUtils.format(bizDate, "yyyyMMdd"));
                executeParamJson.put("bizdateY_M_D", DateFormatUtils.format(bizDate, "yyyy-MM-dd"));

                Date nowDate = new Date();
                executeParamJson.put("nowDayY_M_D", DateFormatUtils.format(nowDate, "yyyy-MM-dd"));
                executeParamJson.put("nowDayYMD", DateFormatUtils.format(nowDate, "yyyyMMdd"));

                executeParamJson.put("merchId", accountInfoDoDB.getAccountNo());
                executeParamJson.put("payChannel", accountInfoDoDB.getBankType());
                ExecDataPhinTaskInput execDataPhinTaskInput = ExecDataPhinTaskInput.builder()
                        .projectId(dataSourceConfig.getDpProjectId())
                        .sql(dpDataSourceConfig.getSqlContent())
                        .executeParamJson(executeParamJson)
                        .build();

                long startTimeMillis = System.currentTimeMillis();
                ExecDataPhinTaskOutput execDataPhinTaskOutput = dataphinTaskService.execDataphinTask(execDataPhinTaskInput);

                long endTimeMillis = System.currentTimeMillis();
                log.info("QueryAccountTransInfoHandler execDPDataSync taskNo={}, execDataPhinTaskInput={}, executionTime={}", taskDoDB.getTaskNo(), execDataPhinTaskInput, endTimeMillis - startTimeMillis);

                DataphinTaskExecuteStatusEnum dataphinTaskExecuteStatusEnum = execDataPhinTaskOutput.getDataphinTaskExecuteStatusEnum();
                if (!DataphinTaskExecuteStatusEnum.SUCCESS.equals(dataphinTaskExecuteStatusEnum)) {
                    // 执行失败
                    transResultStatusEnum = TransResultStatus.FAILED;
                    continue;
                }

                String resultStr = execDataPhinTaskOutput.getResult();
                if (!StringUtils.isBlank(resultStr)) {
                    // 解析 sql 内容
                    JSONArray execResultJsonArray = JSONObject.parseArray(resultStr);
                    if (execResultJsonArray.size() > 1) {
                        List<AccountTransInfoDo> accountTransInfoDoList = Lists.newArrayList();
                        for (int j = 1; j < execResultJsonArray.size(); j++) {
                            JSONArray resultJsonArray = execResultJsonArray.getJSONArray(j);

                            if (resultJsonArray.size() <= 0) {
                                // 汇总数量为空
                                continue;
                            }

                            AccountTransInfoDo accountTransInfoDo = mapDPData2AccountTransInfoDo(resultJsonArray, accountInfoDoDB, bizDate);
                            if (Objects.isNull(accountTransInfoDo)) {
                                continue;
                            }
                            accountTransInfoDoList.add(accountTransInfoDo);
                        }
                        if (!CollectionUtils.isEmpty(accountTransInfoDoList)) {
                            accountTransInfoRepository.insertBatchSelect(accountTransInfoDoList);
                        }
                    }
                }
            } catch (Exception e) {

                log.info("execDPDataSync error", e);
            }
        }

        return ExecDataSyncOutput.builder()
                .transResultStatusEnum(transResultStatusEnum)
                .build();
    }

    /**
     * 下载交易明细，通过文件网关方式
     *
     * @param execDataSyncInput 执行数据同步请求参数
     * @param accountInfoDoDB 账户信息
     * @param taskDoDB 数据同步任务明细
     * @return
     */
    private ExecDataSyncOutput execFileGWDataSync(ExecDataSyncInput execDataSyncInput, AccountInfoDo accountInfoDoDB, TaskDo taskDoDB) {
        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = execDataSyncInput.getDataSourceConfig();
        String accountNo = accountInfoDoDB.getAccountNo();
        AccountDataSyncConfig.FileGWDataSourceConfig filegwConfig = dataSourceConfig.getFilegwConfig();
        String interfaceIdEl = filegwConfig.getInterfaceId();
        interfaceIdEl = interfaceIdEl.replace("${merchId}", accountNo);

        AccountTransInfoFileDownloadRequest accountTransInfoFileDownloadRequest = new AccountTransInfoFileDownloadRequest();
        accountTransInfoFileDownloadRequest.setInterfaceId(interfaceIdEl);
        Date bizDate = execDataSyncInput.getBizDate();

        AccountTransInfoFileDownloadRequest.ReqParam reqParam = new AccountTransInfoFileDownloadRequest.ReqParam();
        String bizDataYMD = DateUtil.dateToString(bizDate, DateUtil.DATA_FORMAT_YMD);
        reqParam.setBizDateYMD(bizDataYMD);
        reqParam.setMerchId(accountNo);

        AccountTransInfoFileDownloadRequest.ExtFormField extFormField = new AccountTransInfoFileDownloadRequest.ExtFormField();
        extFormField.setReqParamStr(AccountTransInfoFileDownloadRequest.ExtFormField.buildReqParamStr(reqParam));
        extFormField.setMerchID(accountNo);
        extFormField.setBizDateYMD(bizDataYMD);

        accountTransInfoFileDownloadRequest.setExtFormField(extFormField);

        AccountTransInfoFileDownloadResponse accountTransInfoFileDownloadResponse = queryTransInfoFileGwClient.downloadTransInfoFile(accountTransInfoFileDownloadRequest);
        String dstPath = accountTransInfoFileDownloadResponse.getDstPath();
        String code = accountTransInfoFileDownloadResponse.getCode();
        ExecDataSyncOutput execDataSyncOutput = ExecDataSyncOutput.builder()
                .transResultStatusEnum(TransResultStatus.FAILED)
                .build();
        if (!FILEGW_SUCCESS_CODE.equals(code) || StringUtils.isBlank(dstPath)) {
            return execDataSyncOutput;
        }

        String bucketName = filegwConfig.getBucketName();
        List<AccountTransInfoDo> accountTransInfoDoList = Lists.newArrayList();

        try {
            @Cleanup InputStream inputStream = ossService.downloadFile(bucketName, dstPath);
            @Cleanup InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            @Cleanup Scanner sc = new Scanner(inputStreamReader);
            while (sc.hasNextLine()) {
                String lineStr = sc.nextLine();
                if (StringUtils.isBlank(lineStr)) {
                    continue;
                }

                AccountTransInfoDo accountTransInfoDo = convertFile2AccountTransInfoDo(lineStr, accountInfoDoDB.getAccountId());
                accountTransInfoDoList.add(accountTransInfoDo);
            }
            if (!CollectionUtils.isEmpty(accountTransInfoDoList)) {
                accountTransInfoRepository.insertBatchSelect(accountTransInfoDoList);
            }
            execDataSyncOutput.setHasNextPage(false);
            execDataSyncOutput.setTransResultStatusEnum(TransResultStatus.SUCCESS);
        } catch (Exception e) {
            log.info("execQueryBalanceFileGWDataSync error", e);

            execDataSyncOutput.setHasNextPage(false);
            execDataSyncOutput.setTransResultStatusEnum(TransResultStatus.FAILED);
        }

        return execDataSyncOutput;
    }

    private AccountTransInfoDo convertFile2AccountTransInfoDo(String lineStr, String accountId) {
        AccountTransInfoDo accountTransInfoDo = new AccountTransInfoDo();
        accountTransInfoDo.setAccountId(accountId);

        String[] lineArray = lineStr.split(",");
        accountTransInfoDo.setBankTransactionDate(parseLineCol2Date(lineArray[1]));
        accountTransInfoDo.setBankSerialNumber(parseLineCol2String(lineArray[2]));
        accountTransInfoDo.setTransactionSerialNumber(parseLineCol2String(lineArray[3]));
        LoanTypeEnum loanTypeEnum = EnumUtils.getEnum(LoanTypeEnum.class, parseLineCol2String(lineArray[4]));
        accountTransInfoDo.setLoanType(loanTypeEnum);
        accountTransInfoDo.setIncurredAmount(Long.valueOf(parseLineCol2String(lineArray[5])));
        accountTransInfoDo.setAccountBalance(Long.valueOf(parseLineCol2String(lineArray[6])));
        accountTransInfoDo.setPurpose(parseLineCol2String(lineArray[7]));
        accountTransInfoDo.setDigest(parseLineCol2String(lineArray[8]));
        accountTransInfoDo.setOppositeAccount(parseLineCol2String(lineArray[9]));
        accountTransInfoDo.setOppositeName(parseLineCol2String(lineArray[10]));
        accountTransInfoDo.setOppositeOpeningBank(parseLineCol2String(lineArray[11]));
        CurrencyEnum currencyEnum = EnumUtils.getEnum(CurrencyEnum.class, parseLineCol2String(lineArray[12]));
        accountTransInfoDo.setCurrency(currencyEnum);
        accountTransInfoDo.setValueDate(parseLineCol2Date(lineArray[13]));
        accountTransInfoDo.setTransactionCode(parseLineCol2String(lineArray[14]));
        accountTransInfoDo.setCheckCode(parseLineCol2String(lineArray[15]));
        accountTransInfoDo.setBookingDate(parseLineCol2Date(lineArray[16]));

        // 认领段
        if (lineArray.length >= 18) {
            String claimCode = parseLineCol2String(lineArray[17]);
            accountTransInfoDo.addExtJsonClaimCode(claimCode);
        }

        return accountTransInfoDo;
    }

    private Date parseLineCol2Date(String lineColStr) {
        lineColStr = parseLineCol2String(lineColStr);
        if (StringUtils.isBlank(lineColStr)) {
            return null;
        }

        return DateUtil.stringToDate(lineColStr, DateUtil.DATA_FORMAT_YMD);
    }

    /**
     * 文件行参数校验
     * @param lineColStr 文件行内容
     * @return 校验后参数内容
     */
    private String parseLineCol2String(String lineColStr) {
        if (StringUtils.isBlank(lineColStr) || "null".equals(lineColStr)) {
            return null;
        }
        return lineColStr;
    }

    private ExecDataSyncOutput execQueryBalanceFileGWDataSync(ExecDataSyncInput execDataSyncInput, AccountInfoDo accountInfoDoDB, TaskDo taskDoDB) {

        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = execDataSyncInput.getDataSourceConfig();
        String accountNo = accountInfoDoDB.getAccountNo();

        AccountDataSyncConfig.FileGWDataSourceConfig filegwConfig = dataSourceConfig.getFilegwConfig();
        String interfaceIdEl = filegwConfig.getInterfaceId();
        interfaceIdEl = interfaceIdEl.replace("${merchId}", accountNo);

        HisBalanceFileDownloadDataRequest hisBalanceFileDownloadDataRequest = new HisBalanceFileDownloadDataRequest();
        hisBalanceFileDownloadDataRequest.setInterfaceId(interfaceIdEl);
        Date bizDate = execDataSyncInput.getBizDate();
        HisBalanceFileDownloadDataRequest.ExtFormField extFormField = new HisBalanceFileDownloadDataRequest.ExtFormField();
        extFormField.setBizDateYMD(DateUtil.dateToString(bizDate, DateUtil.DATA_FORMAT_YMD));
        hisBalanceFileDownloadDataRequest.setExtFormField(extFormField);

        HisBalanceFileDownloadDataResponse hisBalanceFileDownloadDataResponse = queryBalanceFileGwClient.downloadSignResult(hisBalanceFileDownloadDataRequest);
        String dstPath = hisBalanceFileDownloadDataResponse.getDstPath();
        String code = hisBalanceFileDownloadDataResponse.getCode();
        ExecDataSyncOutput execDataSyncOutput = ExecDataSyncOutput.builder()
                .transResultStatusEnum(TransResultStatus.FAILED)
                .build();
        if (!FILEGW_SUCCESS_CODE.equals(code) || StringUtils.isBlank(dstPath)) {
            return execDataSyncOutput;
        }

        String bucketName = filegwConfig.getBucketName();
        try {
            @Cleanup InputStream inputStream = ossService.downloadFile(bucketName, dstPath);
            @Cleanup InputStreamReader inputStreamReader = new InputStreamReader(inputStream);
            @Cleanup BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
            String balance;

            balance = bufferedReader.readLine();
            if (StringUtils.isBlank(balance)) {
                return execDataSyncOutput;
            }

            AccountBalanceInfoDo accountBalanceInfoDo = new AccountBalanceInfoDo();
            accountBalanceInfoDo.setAccountId(accountInfoDoDB.getAccountId());
            Long balanceAmt = Long.valueOf(balance);
            accountBalanceInfoDo.setAccountBalance(balanceAmt);
            accountBalanceInfoDo.setAvailableBalance(balanceAmt);
            accountBalanceInfoDo.setBankTransactionDate(bizDate);
            accountBalanceInfoDo.setBalanceUpdateTime(new Date());

            List<AccountBalanceInfoDo> accountBalanceInfoDoList = Arrays.asList(accountBalanceInfoDo);
            accountBalanceInfoRepository.insertOrUpdateBatchSelect(accountBalanceInfoDoList);
        } catch (IOException e) {
            log.info("execQueryBalanceFileGWDataSync error", e);
        }

        execDataSyncOutput.setHasNextPage(false);
        execDataSyncOutput.setTransResultStatusEnum(TransResultStatus.SUCCESS);

        return execDataSyncOutput;
    }

    private AccountTransInfoDo mapDPData2AccountTransInfoDo(JSONArray dpResult, AccountInfoDo accountInfoDoDB, Date bizDate) {
        AccountTransInfoDo accountTransInfoDo = new AccountTransInfoDo();

        String accountId = accountInfoDoDB.getAccountId();
        accountTransInfoDo.setAccountId(accountId);
        // 交易流水号
        String serialNumber = dpResult.getString(0);
        accountTransInfoDo.setTransactionSerialNumber(serialNumber);
        // 银行流水号
        String bankSerialNumber = dpResult.getString(1);
        accountTransInfoDo.setBankSerialNumber(bankSerialNumber);
        // 借贷类型
        LoanTypeEnum loanTypeEnum = LoanTypeEnum.valueOf(dpResult.getString(2));
        accountTransInfoDo.setLoanType(loanTypeEnum);
        // 发生额
        String incurredAmountStr = dpResult.getString(3);
        if (dpValueIsNotNull(incurredAmountStr)) {
            accountTransInfoDo.setIncurredAmount(Long.valueOf(incurredAmountStr));
        } else {
            return null;
        }
        // 交易后余额
        String accountBalanceStr = dpResult.getString(4);
        if (dpValueIsNotNull(accountBalanceStr)) {
            accountTransInfoDo.setAccountBalance(Long.valueOf(accountBalanceStr));
        }
        // 用途
        String purpose = dpResult.getString(5);
        if (dpValueIsNotNull(purpose)) {
            accountTransInfoDo.setPurpose(purpose);
        }
        // 摘要
        String digest = dpResult.getString(6);
        if (dpValueIsNotNull(digest)) {
            accountTransInfoDo.setDigest(digest);
        }
        // 对方账号
        String oppositeAccount = dpResult.getString(7);
        if (dpValueIsNotNull(oppositeAccount)) {
            accountTransInfoDo.setOppositeAccount(oppositeAccount);
        }
        // 对方户名
        String oppositeName = dpResult.getString(8);
        if (dpValueIsNotNull(oppositeName)) {
            accountTransInfoDo.setOppositeName(oppositeName);
        }
        // 对方开户行
        String oppositeOpeningBank = dpResult.getString(9);
        if (dpValueIsNotNull(oppositeOpeningBank)) {
            accountTransInfoDo.setOppositeOpeningBank(oppositeOpeningBank);
        }
        // 起息日
        String valueDateYMD = dpResult.getString(10);
        if (dpValueIsNotNull(valueDateYMD)) {
            try {
                Date valueDate = DateUtils.parseDate(valueDateYMD, "yyyy-MM-dd");
                accountTransInfoDo.setValueDate(valueDate);
            } catch (ParseException e) {
                log.info("value date format error", e);
            }
        }
        // 交易代码
        String transactionCode = dpResult.getString(11);
        if (dpValueIsNotNull(transactionCode)) {
            accountTransInfoDo.setTransactionCode(transactionCode);
        }
        // 对账码
        String checkCode = dpResult.getString(12);
        if (dpValueIsNotNull(checkCode)) {
            accountTransInfoDo.setCheckCode(checkCode);
        }
        // 凭证编号
        String voucherCode = dpResult.getString(13);
        if (dpValueIsNotNull(voucherCode)) {
            accountTransInfoDo.setVoucherCode(voucherCode);
        }
        // 记账日期
        String bookingDateYMD = dpResult.getString(14);
        if (dpValueIsNotNull(bookingDateYMD)) {
            try {
                Date bookingDate = DateUtils.parseDate(bookingDateYMD, "yyyy-MM-dd");
                accountTransInfoDo.setBookingDate(bookingDate);
            } catch (ParseException e) {
                log.info("booking date format error", e);
            }
        }
        // 结算成功日期
        accountTransInfoDo.setBankTransactionDate(bizDate);
        String settleSuccessDateStr = dpResult.getString(15);
        if (dpValueIsNotNull(settleSuccessDateStr)) {
            try {
                Date settleSuccessDateDate = DateUtils.parseDate(settleSuccessDateStr, "yyyy-MM-dd");
                accountTransInfoDo.setBankTransactionDate(settleSuccessDateDate);
            } catch (ParseException e) {
                log.info("settle success date format error", e);
            }
        }

        // 币种
        accountTransInfoDo.setCurrency(CurrencyEnum.CNY);

        // 认领段
        if (dpResult.size() >= 17) {
            String claimCode = dpResult.getString(16);
            if (dpValueIsNotNull(claimCode)) {
                accountTransInfoDo.addExtJsonClaimCode(claimCode);
            }
        }

        return accountTransInfoDo;
    }

    private boolean dpValueIsNotNull(String value) {
        return !("\\N".equals(value)
                || "NULL".equals(value)
                || StringUtils.isBlank(value));
    }

    private AccountTransInfoDo map2AccountTransInfoDo(AccountInfoDo accountInfoDo, QueryAccountTransInfoPayGwResponse.TransactionInfo transactionInfo) {
        AccountTransInfoDo accountTransInfoDo = new AccountTransInfoDo();
        accountTransInfoDo.setAccountId(accountInfoDo.getAccountId());
        accountTransInfoDo.setBankTransactionDate(transactionInfo.getBankTransactionDate());
        accountTransInfoDo.setBankSerialNumber(transactionInfo.getBankSerialNumber());
        accountTransInfoDo.setTransactionSerialNumber(transactionInfo.getTransactionSerialNumber());
        LoanTypeEnum loanTypeEnum = LoanTypeEnum.valueOf(transactionInfo.getLoanType());
        accountTransInfoDo.setLoanType(loanTypeEnum);
        accountTransInfoDo.setIncurredAmount(transactionInfo.getIncurredAmount());
        accountTransInfoDo.setAccountBalance(transactionInfo.getAccountBalance());
        accountTransInfoDo.setPurpose(transactionInfo.getPurpose());
        accountTransInfoDo.setDigest(transactionInfo.getDigest());
        accountTransInfoDo.setOppositeAccount(transactionInfo.getOppositeAccount());
        accountTransInfoDo.setOppositeName(transactionInfo.getOppositeName());
        accountTransInfoDo.setOppositeOpeningBank(transactionInfo.getOppositeOpeningBank());
        accountTransInfoDo.setValueDate(transactionInfo.getValueDate());
        accountTransInfoDo.setTransactionCode(transactionInfo.getTransactionCode());
        accountTransInfoDo.setCheckCode(transactionInfo.getCheckCode());
        accountTransInfoDo.setVoucherCode(transactionInfo.getVoucherCode());
        accountTransInfoDo.setBookingDate(transactionInfo.getBookingDate());
        accountTransInfoDo.setCurrency(transactionInfo.getCurrency());

        // 扩展字段-认领段
        AccountDataUtils.extractItemNo(transactionInfo.getPurpose()).ifPresent(accountTransInfoDo::addExtJsonClaimCode);

        return accountTransInfoDo;
    }

    private QueryAccountElectronicBillInfoPayGwRequest buildPayGWElectronicBillReqForm(ExecDataSyncInput execDataSyncInput, AccountInfoDo accountInfoDoDB, int currentPage, int pageSize) {
        QueryAccountElectronicBillInfoPayGwRequest.AccountInfo accountInfo = new QueryAccountElectronicBillInfoPayGwRequest.AccountInfo();
        accountInfo.setAccountNo(accountInfoDoDB.getAccountNo());
        QueryAccountElectronicBillInfoPayGwRequest.TransInfo transInfo = new QueryAccountElectronicBillInfoPayGwRequest.TransInfo();
        transInfo.setStartDate(execDataSyncInput.getBizDate());
        transInfo.setEndDate(execDataSyncInput.getBizDate());
        QueryAccountElectronicBillInfoPayGwRequest.PageInfo pageInfo = new QueryAccountElectronicBillInfoPayGwRequest.PageInfo();
        pageInfo.setCurrentPage(execDataSyncInput.getCurrentPage());
        pageInfo.setPageSize(execDataSyncInput.getPageSize());
        QueryAccountElectronicBillInfoPayGwRequest.ThirdChannelForm thirdChannelForm = new QueryAccountElectronicBillInfoPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setTransInfo(transInfo);
        thirdChannelForm.setPageInfo(pageInfo);
        thirdChannelForm.setAccountInfoList(Lists.newArrayList(accountInfo));

        QueryAccountElectronicBillInfoPayGwRequest queryAccountElectronicBillInfoPayGwRequest = new QueryAccountElectronicBillInfoPayGwRequest();
        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = execDataSyncInput.getDataSourceConfig();
        AccountDataSyncConfig.PayGWDataSourceConfig paygwConfig = dataSourceConfig.getPaygwConfig();

        queryAccountElectronicBillInfoPayGwRequest.setAppId(paygwConfig.getAppId());
        queryAccountElectronicBillInfoPayGwRequest.setInterfaceId(paygwConfig.getInterfaceId());
        queryAccountElectronicBillInfoPayGwRequest.setThirdChannelForm(thirdChannelForm);

        return queryAccountElectronicBillInfoPayGwRequest;
    }

    private QueryAccountTransInfoPayGwRequest buildPayGWTransInfoReqForm(ExecDataSyncInput execDataSyncInput, AccountInfoDo accountInfoDoDB, int currentPage, int pageSize) {
        QueryAccountTransInfoPayGwRequest.AccountInfo accountInfo = new QueryAccountTransInfoPayGwRequest.AccountInfo();
        accountInfo.setAccountNo(accountInfoDoDB.getAccountNo());
        QueryAccountTransInfoPayGwRequest.TransInfo transInfo = new QueryAccountTransInfoPayGwRequest.TransInfo();
        transInfo.setStartDate(execDataSyncInput.getBizDate());
        transInfo.setEndDate(execDataSyncInput.getBizDate());
        QueryAccountTransInfoPayGwRequest.PageInfo pageInfo = new QueryAccountTransInfoPayGwRequest.PageInfo();
        pageInfo.setCurrentPage(currentPage);
        pageInfo.setPageSize(pageSize);
        QueryAccountTransInfoPayGwRequest.ThirdChannelForm thirdChannelForm = new QueryAccountTransInfoPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setTransInfo(transInfo);
        thirdChannelForm.setPageInfo(pageInfo);
        thirdChannelForm.setAccountInfoList(Lists.newArrayList(accountInfo));
        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = execDataSyncInput.getDataSourceConfig();
        if (dataSourceConfig.isNeedQueryMerchIdInfo()) {
            // 现金银行编码对应渠道编码
            PayChannelEnum payChannelEnum = EnumUtils.getEnumIgnoreCase(PayChannelEnum.class, accountInfoDoDB.getBankType());
            if (payChannelEnum != null) {
                // 商户号信息
                MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(payChannelEnum, accountInfoDoDB.getAccountNo());
                QueryAccountTransInfoPayGwRequest.MerchInfo merchInfo = new QueryAccountTransInfoPayGwRequest.MerchInfo();
                merchInfo.setMerchId(merchantIdInfo.getMerchantId());
                merchInfo.setMerchIdInfoJson(JSONObject.toJSONString(merchantIdInfo));
                thirdChannelForm.setMerchInfo(merchInfo);
            }
        }

        QueryAccountTransInfoPayGwRequest queryAccountTransInfoPayGwRequest = new QueryAccountTransInfoPayGwRequest();
        AccountDataSyncConfig.PayGWDataSourceConfig payGWConfig = dataSourceConfig.getPaygwConfig();
        queryAccountTransInfoPayGwRequest.setAppId(payGWConfig.getAppId());
        queryAccountTransInfoPayGwRequest.setInterfaceId(payGWConfig.getInterfaceId());
        queryAccountTransInfoPayGwRequest.setThirdChannelForm(thirdChannelForm);
        return queryAccountTransInfoPayGwRequest;
    }

    private QueryAccountBalanceInfoPayGwRequest buildPayGWBalanceReqForm(ExecDataSyncInput execDataSyncInput, AccountInfoDo accountInfoDoDB, int currentPage, int pageSize) {
        QueryAccountBalanceInfoPayGwRequest.AccountInfo accountInfo = new QueryAccountBalanceInfoPayGwRequest.AccountInfo();
        accountInfo.setAccountNo(accountInfoDoDB.getAccountNo());

        QueryAccountBalanceInfoPayGwRequest.TransInfo transInfo = new QueryAccountBalanceInfoPayGwRequest.TransInfo();
        transInfo.setStartDate(execDataSyncInput.getBizDate());
        transInfo.setEndDate(execDataSyncInput.getBizDate());

        QueryAccountBalanceInfoPayGwRequest.PageInfo pageInfo = new QueryAccountBalanceInfoPayGwRequest.PageInfo();
        pageInfo.setCurrentPage(currentPage);
        pageInfo.setPageSize(pageSize);

        QueryAccountBalanceInfoPayGwRequest.ThirdChannelForm thirdChannelForm = new QueryAccountBalanceInfoPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setTransInfo(transInfo);
        thirdChannelForm.setPageInfo(pageInfo);
        thirdChannelForm.setAccountInfoList(Lists.newArrayList(accountInfo));

        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = execDataSyncInput.getDataSourceConfig();
        if (dataSourceConfig.isNeedQueryMerchIdInfo()) {
            // 现金银行编码对应渠道编码
            PayChannelEnum payChannelEnum = EnumUtils.getEnumIgnoreCase(PayChannelEnum.class, accountInfoDoDB.getBankType());
            if (payChannelEnum != null) {
                // 商户号信息
                MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(payChannelEnum, accountInfoDoDB.getAccountNo());
                QueryAccountBalanceInfoPayGwRequest.MerchInfo merchInfo = new QueryAccountBalanceInfoPayGwRequest.MerchInfo();
                merchInfo.setMerchId(merchantIdInfo.getMerchantId());
                merchInfo.setMerchIdInfoJson(JSONObject.toJSONString(merchantIdInfo));
                thirdChannelForm.setMerchInfo(merchInfo);
            }
        }

        QueryAccountBalanceInfoPayGwRequest queryAccountBalanceInfoPayGwRequest = new QueryAccountBalanceInfoPayGwRequest();
        AccountDataSyncConfig.PayGWDataSourceConfig payGWConfig = dataSourceConfig.getPaygwConfig();
        queryAccountBalanceInfoPayGwRequest.setAppId(payGWConfig.getAppId());
        queryAccountBalanceInfoPayGwRequest.setInterfaceId(payGWConfig.getInterfaceId());
        queryAccountBalanceInfoPayGwRequest.setThirdChannelForm(thirdChannelForm);

        return queryAccountBalanceInfoPayGwRequest;
    }

    private AccountBalanceInfoDo map2AccountBalanceInfoDo(AccountInfoDo accountInfoDo, QueryAccountBalanceInfoPayGwResponse.TransactionInfo transactionInfo) {
        AccountBalanceInfoDo accountBalanceInfoDo = new AccountBalanceInfoDo();
        accountBalanceInfoDo.setAccountId(accountInfoDo.getAccountId());

        accountBalanceInfoDo.setAccountBalance(transactionInfo.getAccountBalance());
        accountBalanceInfoDo.setAvailableBalance(transactionInfo.getAvailableBalance());
        accountBalanceInfoDo.setFrozenBalance(transactionInfo.getFrozenBalance());
        accountBalanceInfoDo.setMinProvisions(transactionInfo.getMinProvisions());
        accountBalanceInfoDo.setBankTransactionDate(transactionInfo.getTransactionDate());
        accountBalanceInfoDo.setBalanceUpdateTime(transactionInfo.getBalanceUpdateTime());
        return accountBalanceInfoDo;
    }

    private AccountBalanceInfoBo map2AccountBalanceInfoBo(QueryAccountBalanceInfoPayGwResponse.TransactionInfo transactionInfo) {
        AccountBalanceInfoBo accountBalanceInfoBo = new AccountBalanceInfoBo();

        accountBalanceInfoBo.setAccountBalance(transactionInfo.getAccountBalance());
        accountBalanceInfoBo.setAvailableBalance(transactionInfo.getAvailableBalance());
        accountBalanceInfoBo.setFrozenBalance(transactionInfo.getFrozenBalance());
        accountBalanceInfoBo.setBankTransactionDate(transactionInfo.getBalanceUpdateTime());

        return accountBalanceInfoBo;
    }

    private AccountDataSyncConfig.DataSourceConfig getDataSourceConfig(AccountInfoDo accountInfoDo, TaskTypeEnum taskTypeEnum) {
        String accountNo = accountInfoDo.getAccountNo();
        AccountTypeV2Enum accountTypeV2Enum = accountInfoDo.getAccountType();
        String bankType = accountInfoDo.getBankType();

        AccountDataSyncConfig accountDataSyncConfig = paymentConfigs.getAccountDataSyncConfig();
        AccountDataSyncConfig.OuterDataSourceConfig outerDataSourceConfig = AccountDataSyncConfig.getOuterDataSourceConfig(accountDataSyncConfig, accountTypeV2Enum, taskTypeEnum);
        AccountDataSyncConfig.InnerDataSourceConfig innerDataSourceConfig = AccountDataSyncConfig.getInnerDataSourceConfig(accountDataSyncConfig, accountTypeV2Enum, taskTypeEnum);
        AccountDataSyncConfig.InnerRuleConfig innerRuleConfig = AccountDataSyncConfig.getInnerRuleConfig(accountDataSyncConfig, accountTypeV2Enum, taskTypeEnum);

        AccountDataSyncConfig.DataSourceConfig dataSourceConfig;
        if (useInnerDataSource(taskTypeEnum, accountTypeV2Enum, innerRuleConfig, bankType, accountNo)) {
            // 内部数据源

            dataSourceConfig = innerDataSourceConfig.getInnerDataSourceConfigMap().get(bankType);
            if (Objects.isNull(dataSourceConfig)) {
                dataSourceConfig = innerDataSourceConfig.getInnerDataSourceConfigMap().get(AccountDataSyncConfig.ACCOUNT_DATA_SOURCE_DEFAULT_CONFIG);
            }
            return dataSourceConfig;
        }

        if (Objects.isNull(outerDataSourceConfig)) {
            return null;
        }
        dataSourceConfig = outerDataSourceConfig.getOuterDataSourceConfigMap().get(bankType);
        if (Objects.isNull(dataSourceConfig)) {
            dataSourceConfig = outerDataSourceConfig.getOuterDataSourceConfigMap().get(AccountDataSyncConfig.ACCOUNT_DATA_SOURCE_DEFAULT_CONFIG);
        }
        return dataSourceConfig;
    }

    private boolean useInnerDataSource(TaskTypeEnum taskTypeEnum, AccountTypeV2Enum accountTypeV2Enum, AccountDataSyncConfig.InnerRuleConfig innerRuleConfig, String bankType, String accountNo) {

        if (Objects.isNull(innerRuleConfig)) {
            return false;
        }

        if (TaskTypeEnum.ACCOUNT_TRANS_INFO_SYNC.equals(taskTypeEnum)) {
            // 交易信息
            switch (accountTypeV2Enum) {
                case ACCOUNT_BOOK:
                    // 账簿-内部数据源
                    return true;
                case PAY_CHANNEL:
                case ELECTRONIC_ACCOUNT:
                    // 支付渠道及电子账户-bankType 判断内外部数据源
                    List<String> bankTypeList = innerRuleConfig.getBankTypeList();
                    if (bankTypeList.contains(bankType)) {
                        return true;
                    }
                case BANK:
                    // 银行账户-account_no 判断内外部数据源，内部数据源：account_no 固定，其余外部数据源
                    List<String> accountNoList = innerRuleConfig.getAccountNoList();
                    if (accountNoList.contains(accountNo)) {
                        return true;
                    }
            }
        }

        return false;
    }

    private TaskStatusEnum executeAccountTransInfoSyncTask(AccountInfoBo accountInfoBo, TaskTypeEnum taskTypeEnum, String taskNo, String accountId, String merchDateYMD, int taskExeCountLimit, boolean reSyncDataFlag) {
        TaskDo taskDoDb = taskRepository.getByUKTaskTypeNo(taskTypeEnum, taskNo);

        if (!Objects.isNull(taskDoDb)
                && !TaskStatusEnum.isFinal(taskDoDb.getTaskStatus())) {
            // 存在非终态task，检查对应event是否存在，不存在新增
            String eventNo = taskTypeEnum.getCode() + "_" + taskNo;
            Event event = eventService.getEventWithBlobsByUniqueKeyEventNo(eventNo);

            if (Objects.isNull(event)) {
                createDataSyncEvent(taskTypeEnum, taskNo, taskExeCountLimit);
            }
            return taskDoDb.getTaskStatus();
        }

        GetDataSourceInfoInput getDataSourceInfoInput = GetDataSourceInfoInput.builder()
                .accountInfoDo(accountInfoConverter.mappingAccountInfoBo2Do(accountInfoBo))
                .taskTypeEnum(taskTypeEnum)
                .build();
        GetDataSourceInfoOutput dataSourceInfoOutput = getDataSourceInfo(getDataSourceInfoInput);
        if (Objects.isNull(dataSourceInfoOutput)
                || Objects.isNull(dataSourceInfoOutput.getDataSourceConfig())) {
            return TaskStatusEnum.FAILED;
        }

        Date bizDateYMD = DateUtil.stringToDate(merchDateYMD, DateUtil.DATA_FORMAT_YMD);
        Date now = new Date();
        if (Objects.isNull(taskDoDb)) {
            taskDoDb = TaskDo.createInitTask(taskNo, taskTypeEnum);
            TaskDo.ExtJson extJson = taskDoDb.fetchExtend();
            extJson.setBizDate(bizDateYMD);
            extJson.setAccountId(accountId);

            taskRepository.insert(taskDoDb);
            createDataSyncEvent(taskTypeEnum, taskNo, taskExeCountLimit);
        } else if (TaskStatusEnum.isFinal(taskDoDb.getTaskStatus())
                && (reSyncDataFlag || DateUtils.isSameDay(bizDateYMD, now))) {
            // 数据同步任务终态时重试条件，外部指定重新同步 或者 当天实时查询交易
            // 执行次数重置为 0
            TaskDo.ExtJson extJson = taskDoDb.getExtJson();
            extJson.setExeCount(0);

            TaskDo taskDoRecord = TaskDo.builder()
                    .taskStatus(TaskStatusEnum.INIT)
                    .id(taskDoDb.getId())
                    .extJson(extJson)
                    .build();
            taskRepository.updateByPrimaryKeySelective(taskDoRecord);
            createDataSyncEvent(taskTypeEnum, taskNo, taskExeCountLimit);
        }

        return taskDoDb.getTaskStatus();
    }

    private int createDataSyncEvent(TaskTypeEnum taskTypeEnum, String taskNo, int taskExeCountLimit) {
        try {
            Event event;

            // todo-gzz: error 此处有冗余，待重构
            switch (taskTypeEnum) {
                case ACCOUNT_TRANS_INFO_SYNC:
                    // 执行账户数据同步任务
                    QueryAccountTransInfoEventInput queryAccountTransInfoEventInput = QueryAccountTransInfoEventInput.builder()
                            .taskNo(taskNo)
                            .taskTypeEnum(taskTypeEnum)
                            .taskExeCountLimit(taskExeCountLimit)
                            .build();
                    event = QueryAccountTransInfoHandler.buildEvent(queryAccountTransInfoEventInput);
                    break;
                case ACCOUNT_ELECTRONIC_BILL_INFO_SYNC:
                    QueryAccountElectronicBillInfoEventInput queryAccountElectronicBillInfoEventInput = QueryAccountElectronicBillInfoEventInput.builder()
                            .taskNo(taskNo)
                            .taskTypeEnum(taskTypeEnum)
                            .taskExeCountLimit(taskExeCountLimit)
                            .build();
                    event = QueryAccountElectronicBillInfoHandler.buildEvent(queryAccountElectronicBillInfoEventInput);
                    break;
                case ACCOUNT_BALANCE_INFO_SYNC:
                    QueryAccountBalanceInfoEventInput queryAccountBalanceInfoEventInput = QueryAccountBalanceInfoEventInput.builder()
                            .taskNo(taskNo)
                            .taskTypeEnum(taskTypeEnum)
                            .taskExeCountLimit(taskExeCountLimit)
                            .build();
                    event = QueryAccountBalanceInfoHandler.buildEvent(queryAccountBalanceInfoEventInput);
                    break;
                default:
                    event = null;
            }

            return eventService.insertEvent(event, CommonConst.PAYMENT_SYSTEM_NAME);

        } catch (Exception e) {
            log.error("creat Account Data Sync Task 异常, taskNo={}", taskNo, e);
        }
        return 0;
    }

    /**
     * <merch_date, task_no>
     *
     * @param accountId
     * @param startTime
     * @param endTime
     * @return
     */
    private Map<String, String> getStartEndDateAllTaskNo(String accountId, Date startTime, Date endTime) {

        DateTimeFormatter dateTimeFormatterYMD = DateTimeFormatter.ofPattern("yyyyMMdd");

        String startTimeYMD = DateFormatUtils.format(startTime, "yyyyMMdd");
        LocalDate startLocalDate = LocalDate.parse(startTimeYMD, dateTimeFormatterYMD);

        String endTimeYMD = DateFormatUtils.format(endTime, "yyyyMMdd");
        LocalDate endLocalDate = LocalDate.parse(endTimeYMD, dateTimeFormatterYMD);

        Map<String, String> merchDateTaskNoMap = Maps.newHashMap();
        while (startLocalDate.isBefore(endLocalDate)
                || startLocalDate.isEqual(endLocalDate)) {
            String dateYMD = startLocalDate.format(dateTimeFormatterYMD);
            String taskNo = TaskDo.buildAccountDataSyncTaskNo(accountId, dateYMD);
            merchDateTaskNoMap.put(dateYMD, taskNo);
            startLocalDate = startLocalDate.plusDays(1);
        }

        return merchDateTaskNoMap;
    }

    private QueryAccountDataOutput buildQueryAccountDataOutput(AccountInfoDo accountInfoDo, CreatAccountDataSyncTaskOutput creatAccountDataSyncTaskOutput, PageInfo<AccountTransInfoDo> accountTransInfoDoPageInfo) {
        PageInfo<AccountTransInfoBo> accountTransInfoBoPageInfo = new PageInfo<>();
        accountTransInfoBoPageInfo.setPageNum(accountTransInfoDoPageInfo.getPageNum());
        accountTransInfoBoPageInfo.setPages(accountTransInfoDoPageInfo.getPages());
        accountTransInfoBoPageInfo.setPageSize(accountTransInfoDoPageInfo.getPageSize());
        accountTransInfoBoPageInfo.setTotal(accountTransInfoDoPageInfo.getTotal());
        accountTransInfoBoPageInfo.setHasNextPage(accountTransInfoDoPageInfo.isHasNextPage());

        List<AccountTransInfoBo> accountTransInfoBoList = accountInfoConverter.mappingListAccountTransInfoDo2Bo(accountTransInfoDoPageInfo.getList());
        accountTransInfoBoPageInfo.setList(accountTransInfoBoList);

        AccountInfoBo accountInfoBo = accountInfoConverter.mappingAccountInfoDo2Bo(accountInfoDo);

        QueryAccountDataOutput<AccountTransInfoBo> queryAccountDataOutput = new QueryAccountDataOutput<>();
        queryAccountDataOutput.setTaskStatusEnum(creatAccountDataSyncTaskOutput.getTaskStatusEnum());
        queryAccountDataOutput.setAccountInfoBo(accountInfoBo);
        queryAccountDataOutput.setDataPageInfo(accountTransInfoBoPageInfo);
        return queryAccountDataOutput;
    }

    private QueryAccountDataOutput buildQueryAccountElectronicBillOutput(AccountInfoDo accountInfoDo, CreatAccountDataSyncTaskOutput creatAccountDataSyncTaskOutput, PageInfo<AccountElectronicBillInfoDo> accountElectronicBillInfoDoPageInfo) {
        PageInfo<AccountElectronicBillInfoBo> electronicBillInfoBoPageInfo = new PageInfo<>();
        electronicBillInfoBoPageInfo.setPageNum(accountElectronicBillInfoDoPageInfo.getPageNum());
        electronicBillInfoBoPageInfo.setPages(accountElectronicBillInfoDoPageInfo.getPages());
        electronicBillInfoBoPageInfo.setPageSize(accountElectronicBillInfoDoPageInfo.getPageSize());
        electronicBillInfoBoPageInfo.setTotal(accountElectronicBillInfoDoPageInfo.getTotal());
        electronicBillInfoBoPageInfo.setHasNextPage(accountElectronicBillInfoDoPageInfo.isHasNextPage());

        List<AccountElectronicBillInfoBo> accountElectronicBillInfoBoList = accountInfoConverter.mappingListAccountElectronicBillInfoDo2Bo(accountElectronicBillInfoDoPageInfo.getList());
        electronicBillInfoBoPageInfo.setList(accountElectronicBillInfoBoList);

        AccountInfoBo accountInfoBo = accountInfoConverter.mappingAccountInfoDo2Bo(accountInfoDo);

        QueryAccountDataOutput<AccountElectronicBillInfoBo> queryAccountElectronicBillOutput = new QueryAccountDataOutput<>();
        queryAccountElectronicBillOutput.setTaskStatusEnum(creatAccountDataSyncTaskOutput.getTaskStatusEnum());
        queryAccountElectronicBillOutput.setAccountInfoBo(accountInfoBo);
        queryAccountElectronicBillOutput.setDataPageInfo(electronicBillInfoBoPageInfo);
        return queryAccountElectronicBillOutput;
    }

    private QueryAccountDataOutput buildQueryAccountBalanceInfoOutput(AccountInfoDo accountInfoDo, CreatAccountDataSyncTaskOutput creatAccountDataSyncTaskOutput, PageInfo<AccountBalanceInfoDo> accountBalanceInfoDoPageInfo) {
        PageInfo<AccountBalanceInfoBo> accountBalanceInfoBoPageInfo = new PageInfo<>();
        accountBalanceInfoBoPageInfo.setPageNum(accountBalanceInfoDoPageInfo.getPageNum());
        accountBalanceInfoBoPageInfo.setPages(accountBalanceInfoDoPageInfo.getPages());
        accountBalanceInfoBoPageInfo.setPageSize(accountBalanceInfoDoPageInfo.getPageSize());
        accountBalanceInfoBoPageInfo.setTotal(accountBalanceInfoDoPageInfo.getTotal());
        accountBalanceInfoBoPageInfo.setHasNextPage(accountBalanceInfoDoPageInfo.isHasNextPage());

        List<AccountBalanceInfoBo> accountBalanceInfoBoList = accountInfoConverter.mappingListAccountBalanceInfoDo2Bo(accountBalanceInfoDoPageInfo.getList());
        accountBalanceInfoBoPageInfo.setList(accountBalanceInfoBoList);

        AccountInfoBo accountInfoBo = accountInfoConverter.mappingAccountInfoDo2Bo(accountInfoDo);

        QueryAccountDataOutput<AccountBalanceInfoBo> queryAccountBalanceOutput = new QueryAccountDataOutput<>();
        queryAccountBalanceOutput.setTaskStatusEnum(creatAccountDataSyncTaskOutput.getTaskStatusEnum());
        queryAccountBalanceOutput.setAccountInfoBo(accountInfoBo);
        queryAccountBalanceOutput.setDataPageInfo(accountBalanceInfoBoPageInfo);
        return queryAccountBalanceOutput;
    }
}
