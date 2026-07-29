package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.service.lend.v3.AssetFeatureHubService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 资金包特征拉取任务
 *
 * @author 付晓飞
 * @date 2024/8/12 下午8:23
 */
@Slf4j
@JobInfo(jobName = "assetFeatureFetchJob")
public class AssetFeatureHubFetchJob extends JobExecutor {

    @Autowired
    private AssetFeatureHubService assetFeatureHubService;

    @Override
    public JobResult execute(String externalData) {
        log.info("assetFeatureFetchJob execute");
        assetFeatureHubService.saveFeatureHub(true);
        return JobResult.success();
    }

}
