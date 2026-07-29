package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.job.base.AbstractJobConfigExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.service.UserRegisterDataFixService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;

/**
 * 假注册表数据修复
 */
@JobInfo(jobName = "userRegisterDataFixJob")
@Slf4j
public class UserRegisterDataFixJob extends AbstractJobConfigExecutor<JobConfig> {

	@Autowired
	private UserRegisterDataFixService userRegisterDataFixService;

	@Override
	protected List<JobConfig> getTasks(JobConfig jobConfig) {
		return Collections.singletonList(jobConfig);
	}

	@Override
	protected List<JobConfig> getShardingTasks(List<JobConfig> allTasks, JobConfig jobConfig) {
		return allTasks;
	}

	@Override
	protected boolean handleTask(JobConfig o) {
		userRegisterDataFixService.dataFix(Integer.parseInt(o.getStartRangeValue()), Integer.parseInt(o.getEndRangeValue()));
		return true;
	}

}
