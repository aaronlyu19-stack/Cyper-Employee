package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.loancorebatch.TestCutDayService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * @author zfl
 * @date 2024/9/25 14:39
 */
@Slf4j
@JobInfo(jobName = "testStartJob")
public class TestStartJob extends JobExecutor {
    @Autowired
    private TestCutDayService testCutDayService;
    @Autowired
    @Qualifier("lcBatchTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;
    @Value("${dailyPodSize:1}")
    private String dailyPodSize;

    @Override
    public JobResult execute(String externalData) {

        try {
            for (int i = 0; i < Integer.parseInt(dailyPodSize); i++) {
                int pod = i;
                taskExecutor.execute(() -> {
                    try {
                        testCutDayService.run(externalData, pod);
                    } catch (Exception e) {
                        log.warn("执行失败", e);
                        throw new RuntimeException(e);
                    }
                });
            }

        } catch (Exception e) {
            log.warn("job执行出错", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE + "JOB执行出错");
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
