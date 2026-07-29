package cn.caijiajia.payment.job;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.AccountDataSyncConfig;
import cn.caijiajia.payment.common.enums.AccountStatusEnum;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.TaskTypeEnum;
import cn.caijiajia.payment.domain.bo.account.CreatAccountDataSyncTaskInput;
import cn.caijiajia.payment.domain.bo.account.converter.AccountInfoConverter;
import cn.caijiajia.payment.domain.bo.common.account.SyncAccountTransInfoReq;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountInfoPageableDo;
import cn.caijiajia.payment.repository.manager.master.IAccountInfoRepository;
import cn.caijiajia.payment.service.account.IAccountDataService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 同步账户信息(代付)
 */
@Slf4j
@Service
@JobInfo(jobName = "syncAccountTransInfoJob")
public class SyncAccountTransInfoJob extends JobExecutor {

    @Autowired
    private IAccountInfoRepository accountInfoRepository;

    @Autowired
    private IAccountDataService accountDataService;

    @Autowired
    private AccountInfoConverter accountInfoConverter;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Override
    public JobResult execute(String externalData) {
        SyncAccountTransInfoReq syncAccountTransInfoReq = fetchReq(externalData);

        AccountTypeV2Enum accountTypeV2Enum = syncAccountTransInfoReq.getAccountTypeV2Enum();
        if (accountTypeV2Enum == null) {
            return new JobResult(JobCodeMessages.CANCEL_CODE, "accountTypeV2Enum 参数缺失，退出执行");
        }

        AccountDataSyncConfig accountDataSyncConfig = paymentConfigs.getAccountDataSyncConfig();
        Map<TaskTypeEnum, AccountDataSyncConfig.AccountDataSourceConfig> accountTypeDataConfigMap =
                AccountDataSyncConfig.getAccountDataSourceConfigMap(accountDataSyncConfig, accountTypeV2Enum);

        AccountInfoPageableDo queryParam = buildAccountInfoPageableDo(syncAccountTransInfoReq);
        PageInfo<AccountInfoDo> accountInfoDoPageInfo = accountInfoRepository.listAccountInfoPage(queryParam);
        List<AccountInfoDo> accountInfoDoList = accountInfoDoPageInfo.getList();
        while (CollectionUtils.isNotEmpty(accountInfoDoList)) {
            accountInfoDoList.forEach(accountInfoDo -> {
                TaskTypeEnum reqTaskTypeEnum = syncAccountTransInfoReq.getTaskTypeEnum();
                if (reqTaskTypeEnum != null) {
                    // 指定任务类型，只创建指定类型任务
                    createTask(accountInfoDo, reqTaskTypeEnum, syncAccountTransInfoReq);

                } else {
                    // 未指定任务类型，创建所有任务
                    accountTypeDataConfigMap.keySet().forEach(taskTypeEnum ->
                            createTask(accountInfoDo, taskTypeEnum, syncAccountTransInfoReq)
                    );
                }
            });

            queryParam.setPageNum(accountInfoDoPageInfo.getNextPage());
            queryParam.setPageSize(accountInfoDoPageInfo.getPageSize());
            accountInfoDoPageInfo = accountInfoRepository.listAccountInfoPage(queryParam);
            accountInfoDoList = accountInfoDoPageInfo.getList();
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private SyncAccountTransInfoReq fetchReq(String externalData) {
        SyncAccountTransInfoReq req = JSON.parseObject(externalData, SyncAccountTransInfoReq.class);

        Calendar calendar = Calendar.getInstance();
        Date nowDate = new Date();
        Date yesterday = DateUtils.addDays(nowDate, -1);
        calendar.setTime(yesterday);
        if (Objects.isNull(req.getStartTime())) {
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            req.setStartTime(calendar.getTime());
        }

        if (Objects.isNull(req.getEndTime())) {
            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
            calendar.set(Calendar.MILLISECOND, 999);
            req.setEndTime(calendar.getTime());
        }
        return req;
    }

    private AccountInfoPageableDo buildAccountInfoPageableDo(SyncAccountTransInfoReq req) {
        AccountInfoPageableDo accountInfoPageableDo = new AccountInfoPageableDo();
        accountInfoPageableDo.setAccountId(req.getAccountId());
        accountInfoPageableDo.setAccountNo(req.getAccountNo());
        accountInfoPageableDo.setAccountType(req.getAccountTypeV2Enum());
        accountInfoPageableDo.setAccountStatus(AccountStatusEnum.NORMAL.getCode());
        return accountInfoPageableDo;
    }

    private void createTask(AccountInfoDo accountInfoDo, TaskTypeEnum taskTypeEnum, SyncAccountTransInfoReq syncAccountTransInfoReq) {
        CreatAccountDataSyncTaskInput creatAccountDataSyncTaskInput =
                CreatAccountDataSyncTaskInput.creatAccountDataSyncTaskInput(
                        accountInfoConverter.mappingAccountInfoDo2Bo(accountInfoDo),
                        syncAccountTransInfoReq.getStartTime(),
                        syncAccountTransInfoReq.getEndTime(),
                        taskTypeEnum,
                        true
                );

        switch (taskTypeEnum) {
            case ACCOUNT_BALANCE_INFO_SYNC:
                // 余额信息，历史余额
                accountDataService.creatAccountDataSyncTask(creatAccountDataSyncTaskInput);
                break;
            case ACCOUNT_ELECTRONIC_BILL_INFO_SYNC:
                // 回执单信息
                accountDataService.creatAccountDataSyncTask(creatAccountDataSyncTaskInput);
                break;
            case ACCOUNT_TRANS_INFO_SYNC:
                // 交易信息
                accountDataService.creatAccountDataSyncTask(creatAccountDataSyncTaskInput);
                break;
            default:
        }
    }

}
