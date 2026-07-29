package cn.caijiajia.customercenter.migration.job;

import cn.caijiajia.customercenter.migration.job.datasyn.HistoryDataSynService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * 历史数据手动同步补偿job 执行时务必确认任务已执行结束
 *
 * @author 黄昊
 * @date 2024/7/22 6:01 PM
 */
@JobInfo
@Slf4j
public class HistoryDataManualSynJob extends JobExecutor {

    @Resource
    private HistoryDataSynService historyDataSynService;

    @Override
    public JobResult execute(String externalData) {
        List<String> taskCodes = Arrays.asList(externalData.split(","));
        if (CollectionUtils.isEmpty(taskCodes)) {
            return JobResult.success();
        }
        historyDataSynService.manualSataSynRetry(taskCodes);
        return JobResult.success();
    }
}
