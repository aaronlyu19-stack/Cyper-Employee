package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserLoginRecord;
import cn.caijiajia.user.job.base.AbstractJobConfigExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.mapper.UserLoginRecordMapper;
import cn.caijiajia.user.utils.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


@Slf4j
@Service
@JobInfo
@RequiredArgsConstructor
public class UserFirstLoginAtSyncJob extends AbstractJobConfigExecutor<User> {

    private final UserLoginRecordMapper userLoginRecordMapper;
    private final UserDao userDao;


    /**
     * 获取任务
     *
     * @param jobConfig 任务配置
     * @return 任务列表
     */
    @Override
    protected List<User> getTasks(JobConfig jobConfig) {
        Date startDate = DateUtil.String2Date(jobConfig.getStartRangeValue(), DateUtil.NYRSFM_1);
        Date endDate = DateUtil.String2Date(jobConfig.getEndRangeValue(), DateUtil.NYRSFM_1);
        int limitCount = jobConfig.getLimitCount();
        return userDao.findAllNonFirstLoginAtBeforeAt(limitCount, startDate, endDate);
    }

    /**
     * 分片处理任务
     *
     * @param allTasks  所有任务
     * @param jobConfig
     * @return
     */
    @Override
    protected List<User> getShardingTasks(List<User> allTasks, JobConfig jobConfig) {
        if (jobConfig.getShardingTotal() <= 1) {
            return allTasks;
        }
        return allTasks.stream().filter(o -> Math.abs(o.getUid().hashCode() % jobConfig.getShardingTotal()) == jobConfig.getShardingItem()).collect(Collectors.toList());
    }

    /**
     * 处理任务
     *
     * @param user 用户
     * @return 处理结果
     */
    @Override
    protected boolean handleTask(User user) {
        try {
            if (Objects.nonNull(user.getFirstLoginAt())) {
                return true;
            }
            UserLoginRecord firstLoginRecord = userLoginRecordMapper.getFirstLoginByUid(user.getUid());
            if (firstLoginRecord == null) {
                log.warn("用户首登时间同步已忽略，缺少首登记录。 uid={}", user.getUid());
                return true;
            }
            int effectRows = userDao.saveFirstLoginAtIfNotYet(user.getUid(), firstLoginRecord.getCreatedAt());
            log.info("用户首登时间同步完成：uid={}, effectRows={}", user.getUid(), effectRows);
        } catch (Exception e) {
            log.warn("用户首登时间同步失败，uid={}", user.getUid(), e);
        }
        return super.handleTask(user);
    }
}
