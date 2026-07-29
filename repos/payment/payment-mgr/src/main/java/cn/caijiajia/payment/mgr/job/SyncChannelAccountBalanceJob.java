package cn.caijiajia.payment.mgr.job;

import cn.caijiajia.payment.common.constant.CommonConst;
import cn.caijiajia.payment.mgr.service.account.AccountManageService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONArray;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 自动同步账户余额
 *
 * @author: wuqingwu
 * @create: 2025/09/10 15:45
 */
@Slf4j
@Service
@JobInfo(jobName = "syncChannelAccountBalanceJob")
public class SyncChannelAccountBalanceJob extends JobExecutor {

    @Autowired
    private AccountManageService accountManageService;

    /**
     *  自动同步账户余额
     * @param externalData 外部参数
     * @return 结果
     */
    @Override
    public JobResult execute(String externalData) {
        if(StringUtils.isBlank(externalData)){
            log.error("syncChannelAccountBalanceJob任务参数为空");
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        List<String> accountIds = JSONArray.parseArray(externalData, String.class);
        if(CollectionUtils.isEmpty(accountIds)){
            log.warn("syncChannelAccountBalanceJob任务参数为空,不执行任务");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        //依次查询账户余额
        accountIds.forEach(item -> {
            accountManageService.queryAccountBalance(item, CommonConst.PAYMENT_SYSTEM_NAME);
        });
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
