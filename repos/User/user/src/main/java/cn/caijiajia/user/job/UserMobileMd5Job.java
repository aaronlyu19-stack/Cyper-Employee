package cn.caijiajia.user.job;

import cn.caijiajia.schedulerplus.client.*;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.mapper.UserMobileHashMapper;
import com.google.common.base.Charsets;
import com.google.common.hash.Hashing;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * @description: JCYW-408 user老数据mobile没有md5
 * @author: huangxin
 * @create: 2019-02-15 16:55
 **/
@JobInfo(jobName = "userMobileMd5Job")
@Slf4j
public class UserMobileMd5Job extends JobExecutor {

    private int batchSize = 100;

    private String startUid;

    @Autowired
    private UserDao userDao;

    @Autowired
    private UserMobileHashMapper userMobileHashMapper;

    @Override
    public JobResult execute(final String jobScheduleId, String externalData) {

        startUid = "0";
        while (JobManager.getRunningFlag(jobScheduleId)) {
            List<User> users = userDao.selectUserByBatch(startUid, batchSize);
            log.info("query batch user success, size = {}, startUid = {}", users.size(), startUid);
            if (!CollectionUtils.isEmpty(users)) {
                for (User user : users) {
                    try {
                        String mobile = user.getMobile();
                        if (!StringUtils.isEmpty(mobile)) {
                            String mobileMd5 = Hashing.md5().newHasher().putString(mobile, Charsets.UTF_8).hash().toString();
                            String selectedUid = userMobileHashMapper.getUidByMobileHash(mobileMd5);
                            if (StringUtils.isEmpty(selectedUid)) {
                                log.info("add userMd5, md5 = {}, uid = {}", mobileMd5, user.getUid());
                                userMobileHashMapper.save(mobileMd5, user.getUid(), mobile);
                            }
                        }
                    } catch (Exception e) {
                        log.error("check userMd5 catch exception. uid = {}", user.getUid(), e);
                    }
                    startUid = user.getUid();
                }
            } else {
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }
            try {
                Thread.sleep(1000);
            } catch (Exception e) {
                log.error("Thread.sleep catched InterruptedException.", e);
            }
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}