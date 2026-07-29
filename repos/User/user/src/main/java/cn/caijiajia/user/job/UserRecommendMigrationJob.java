package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.domain.UserRecommendMigration;
import cn.caijiajia.user.job.base.AbstractJobConfigExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.mapper.UserRecommendMigrationMapper;
import cn.caijiajia.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户个性化推荐迁移任务
 */
@Service
@JobInfo
@Slf4j
public class UserRecommendMigrationJob extends AbstractJobConfigExecutor<UserRecommendMigration> {
	@Autowired
	private UserRecommendMigrationMapper userRecommendMigrationMapper;

	@Autowired
	private UserService userService;

	@Override
	protected List<UserRecommendMigration> getTasks(JobConfig jobConfig) {
		// 查询未迁移的数据，每次查询jobConfig.getLimitCount()条记录
		return userRecommendMigrationMapper.selectByMigrated(false, jobConfig.getLimitCount());
	}

	@Override
	protected List<UserRecommendMigration> getShardingTasks(List<UserRecommendMigration> allTasks, JobConfig jobConfig) {
		// 根据uid进行分片处理
		return allTasks.stream().filter(ut -> Math.abs(ut.getUid().hashCode() % jobConfig.getShardingTotal()) == jobConfig.getShardingItem()
		).collect(java.util.stream.Collectors.toList());
	}

	@Override
	protected boolean handleTask(UserRecommendMigration userRecommend) {
		try {
			userService.updateUserRecommendSwitch(userRecommend.getUid(), userRecommend.getOpenSwitch() == 1 ? "ON" : "OFF");
			// 更新迁移状态为已迁移
			userRecommend.setMigrated(true);
			userRecommendMigrationMapper.updateByPrimaryKeySelective(userRecommend);
			return true;
		} catch (Exception e) {
			log.error("迁移用户推荐开关失败，uid: {}", userRecommend.getUid(), e);
			return false;
		}
	}
}