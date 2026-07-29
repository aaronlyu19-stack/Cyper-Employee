package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.Optional;

@JobInfo(jobName = "systemStatusJob")
public class SystemStatusJob extends JobExecutor {

    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;

    @Override
    public JobResult execute(String externalData) {
        final SystemStatusDO systemStatusDO = Optional.ofNullable(dailyRepositoryProxy.querySystemStatus()).orElse(new SystemStatusDO());
        LocalDate now = LocalDate.now();
        if(StringUtils.isNotEmpty(externalData)){
            now = now.plusDays(Integer.parseInt(externalData));
        }
        systemStatusDO.setBusinessDate(now)
                .setProcessDate(now.minusDays(1))
                .setLastProcessDate(now.minusDays(2));
        dailyRepositoryProxy.save(systemStatusDO);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
