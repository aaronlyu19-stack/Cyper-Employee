package cn.caijiajia.loancore.loancorebatch;

import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.BatchGlobalContext;
import cn.caijiajia.loancore.loancorebatch.processor.daily.TestDailyCuttingJobConfig;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.ext.JobExecutionService;
import cn.caijiajia.loancore.springbatch.ext.SpringBatchContext;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;


/**
 * 测试环境日切
 *
 * @author zfl
 * @date 2024/10/28 15:00
 */
@Slf4j
@Service
public class TestCutDayService {

    @Autowired
    private JobExecutionService jobExecutionService;
    @Value("${dailyPodSize:1}")
    private String dailyPodSize;
    @Value("${graceSeconds:300}")
    private String graceSeconds;
    @Value("${dailyWaitTime:1000}")
    private String dailyWaitTime;
    private static final String PROCESS_DATE = "processDate";
    private static final String BILL_NO = "billNo";


    public void run(String executeParam, int pod) {
        try {
            String[] split = executeParam.split(StringPool.COMMA);
            ExceptionUtils.checkArgument(split.length == 2, "请求参格式错误，例：2024-11-11,CH202410181000024");
            String processDate = split[0];
            String billNo = split[1];
            // ~ 构建执行参数
            Map<String, String> jobParameters = Maps.newHashMap();
            jobParameters.put(PROCESS_DATE, processDate);
            jobParameters.put(BILL_NO, billNo);
            BatchGlobalContext.setBizDate(DateUtil.convertLocalDate(processDate));
            BatchGlobalContext.setBillNo(billNo);

            // ~ 校验日切状态(日切中不允许重新触发)
            SpringBatchContext springBatchContext = jobExecutionService.loadSpringBatchContext(TestDailyCuttingJobConfig.JOB_NAME, jobParameters);
            if (Objects.nonNull(springBatchContext)) {
                JobExecution jobExecution = springBatchContext.getJobExecution();

                // ~ 日切成功不允许重新触发
                if (BatchStatus.COMPLETED.equals(jobExecution.getStatus())) {
                    log.warn("日切成功不允许重复触发");
                    return;
                }

                if (jobExecution.isRunning()) {
                    log.warn("job正在执行，不能重复触发");
                    return;
                }
            }

            int podSize = Integer.parseInt(dailyPodSize);
            // ~ pod 0只执行job
            if (pod == 0) {
                try {
                    jobExecutionService.runJob(TestDailyCuttingJobConfig.JOB_NAME, jobParameters);
                } catch (Exception e) {
                    log.warn("job启动异常", e);
                    throw new RuntimeException(e);
                }
                return;
            }
            // ~ 传入的pod异常时，直接返回
            if (pod >= podSize) {
                log.warn("非法pod:{}", pod);
                return;
            }
            try {
                jobExecutionService.executeStepExecution(TestDailyCuttingJobConfig.JOB_NAME, pod, jobParameters, Long.valueOf(dailyWaitTime));
            } catch (InterruptedException e) {
                log.warn("job执行器执行异常", e);
                throw new RuntimeException(e);
            }
        } catch (Exception e) {
            log.warn("日切任务执行失败", e);
            throw e;
        } finally {
            // ~ 清除业务日期缓存
            BatchGlobalContext.clearBizDate();
        }
    }
}
