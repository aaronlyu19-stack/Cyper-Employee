package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.domain.LongSession;
import cn.caijiajia.user.domain.Session;
import cn.caijiajia.user.domain.SessionTemp;
import cn.caijiajia.user.job.base.AbstractJobConfigExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.mapper.LongSessionMapper;
import cn.caijiajia.user.mapper.SessionMapper;
import cn.caijiajia.user.mapper.SessionTempMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 长session续期的job
 * @author : zds
 * @date : 2024/5/23 9:18
 */
@JobInfo(jobName = "refreshSessionJob")
@Slf4j
public class RefreshSessionJob extends AbstractJobConfigExecutor<SessionTemp> {
	@Autowired
	private SessionTempMapper sessionTempMapper;

	@Autowired
	private LongSessionMapper longSessionMapper;

	@Autowired
	private SessionMapper sessionMapper;

	@Override
	protected List<SessionTemp> getTasks(JobConfig jobConfig) {
		return sessionTempMapper.selectLimit(jobConfig.getLimitCount());
	}

	@Override
	protected List<SessionTemp> getShardingTasks(List<SessionTemp> allTasks, JobConfig jobConfig) {
		return allTasks.stream().filter(o -> {
			String uid = o.getUid();
			return Math.abs(uid.hashCode() % jobConfig.getShardingTotal()) == jobConfig.getShardingItem();
		}).collect(Collectors.toList());
	}

	@Override
	protected boolean handleTask(SessionTemp o) {
		String uid = o.getUid();
		String appName = o.getAppName();
		Session session = sessionMapper.findSessionByUidAndAppName(uid, appName);
		if (session == null) {
			log.info("session 为空");
			sessionTempMapper.deleteByPrimaryKey(uid, appName);
			return true;
		}
		LongSession longSession = longSessionMapper.selectByUidAndAppName(uid, appName);
		if (longSession == null) {
			log.info("longSession 为空");
			sessionTempMapper.deleteByPrimaryKey(uid, appName);
			return true;
		}

		longSession.setUpdatedAt(session.getUpdatedAt());
		longSessionMapper.updateByPrimaryKeySelective(longSession);
		sessionTempMapper.deleteByPrimaryKey(uid, appName);
		return true;
	}
}
