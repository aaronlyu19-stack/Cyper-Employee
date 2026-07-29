package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.loancorebatch.CutDayService;
import cn.caijiajia.loancore.loancorebatch.processor.daily.DailyCuttingJobConfig;
import cn.caijiajia.schedulerplus.client.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;

import java.util.Collections;

/**
 * @author zfl
 * @date 2024/9/25 14:39
 */
@Slf4j
@JobInfo(jobName = "startJob")
public class StartJob extends JobExecutor {

    @Value("${dailyPodSize:1}")
    private String dailyPodSize;

    @Autowired
    private CutDayService cutDayService;

    private static final String RETRY = "retry";

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            cutDayService.run(
                    shardingContext.getShardingItem(),
                    dailyPodSize,
                    DailyCuttingJobConfig.JOB_NAME,
                    StringUtils.isEmpty(externalData) ? null : Collections.singletonMap(RETRY, externalData)
            );
        } catch (Exception e) {
            log.warn("job执行出错", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE + "JOB执行出错");
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    @Override
    public JobResult execute(String externalData) {
        try {
            ExtData extData = extData(externalData);
            cutDayService.run(
                    extData.getPodIndex(),
                    dailyPodSize,
                    DailyCuttingJobConfig.JOB_NAME,
                    StringUtils.isEmpty(extData.getRetryFlag()) ? null : Collections.singletonMap(RETRY, extData.getRetryFlag())
            );
        } catch (Exception e) {
            log.warn("job执行出错", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE + "JOB执行出错");
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


    /**
     *      * 1.指定pod执行
     *      * 2.执行外部参数
     * @param externalData 参数
     * @return ExtData
     */
    public ExtData extData(String externalData) {
        if (StringUtils.isEmpty(externalData)) {
            return new ExtData(null, null);
        }
        String[] array = StringUtils.split(externalData, ",");
        return new ExtData(array[0], Integer.parseInt(array[1]));

    }

    /**
     * 扩展参数
     */
    @Setter
    @Getter
    @AllArgsConstructor
    public static class ExtData {
        private String retryFlag;
        private Integer podIndex;
    }
}
