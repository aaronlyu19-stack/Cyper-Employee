package cn.caijiajia.customercenter.migration.job;

import cn.caijiajia.customercenter.migration.job.datasyn.IncrementDataSynService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 增量数据手动补偿处理job
 *
 * @author 黄士民
 * @date 2024/7/27 16:02
 */
@JobInfo
@Slf4j
public class IncrementDataManualSynJob extends JobExecutor {

    @Resource
    private IncrementDataSynService incrementDataSynService;

    /**
     * 此方法接口id为入参，以，分割
     *
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        List<Long> incrementIdList = Arrays.stream(externalData.split(",")).map(id -> Long.parseLong(id.trim())).collect(Collectors.toList());
        incrementDataSynService.incrementDataManualSyn(incrementIdList);
        return JobResult.success();
    }
}
