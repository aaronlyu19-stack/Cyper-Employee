package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.AccountDTO;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 账户配置任务
 */
@JobInfo(jobName = "accountConfigJob")
public class AccountConfigJob extends JobExecutor {

    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    @Override
    public JobResult execute(String externalData) {
        List<AccountDTO> accountDTOList = JSONObject.parseArray(externalData, AccountDTO.class);
        accountDTOList.forEach(accountDTO -> accountRepositoryProxy.saveAccountConfig(accountDTO));
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
