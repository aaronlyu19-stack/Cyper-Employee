package cn.caijiajia.user.job;

import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.user.common.constant.UserConstants;
import cn.caijiajia.user.common.msg.UserClosedMsg;
import cn.caijiajia.user.domain.UserClosedListHistory;
import cn.caijiajia.user.job.base.AbstractJobExecutor;
import cn.caijiajia.user.job.base.JobConfig;
import cn.caijiajia.user.mapper.UserClosedListHistoryMapper;
import com.google.common.collect.Lists;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;

/**
 * UserClosedListHistoryJob
 *
 * @author huangchengkang
 * @date 2022/5/24 13:04
 */
@Slf4j
@JobInfo(jobName = "UserClosedListHistoryJob")
public class UserClosedListHistoryJob
        extends AbstractJobExecutor<UserClosedListHistory, UserClosedListHistoryJob.Config> {

    @Autowired
    private UserClosedListHistoryMapper userClosedListHistoryMapper;

    @Resource(name = "asyncRabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    /**
     * 获取任务
     *
     * @param jobConfig
     * @return
     */
    @Override
    protected List<UserClosedListHistory> getTasks(Config jobConfig) {
        return userClosedListHistoryMapper.selectByStatusAndLimit(jobConfig.getStatus(), jobConfig.getLimitCount());
    }

    /**
     * 处理任务
     *
     * @param userClosedListHistory
     * @return
     */
    @Override
    protected boolean handleTask(UserClosedListHistory userClosedListHistory) {
        UserClosedMsg userClosedMsg = UserClosedMsg.builder()
                .uid(userClosedListHistory.getUid())
                .mobile(userClosedListHistory.getMobile())
                .closedTime(userClosedListHistory.getUpdatedAt())
                .source(UserClosedListHistoryJob.class.getSimpleName())
                .build();
        rabbitTemplate.convertAndSend(UserConstants.EXCHANGE_USER_CLOSED_LIST, null, Lists.newArrayList(userClosedMsg));
        userClosedListHistoryMapper.updateUserClosedListHistoryStatusByLock(userClosedMsg.getUid(),
                userClosedListHistory.getStatus(),"RUN");
        return true;
    }

    @Data
    static class Config extends JobConfig {

        /**
         * 批量大小
         */
        private List<String> status = Lists.newArrayList("CLOSED","FAILED", "EXCEPTION");

    }

}
