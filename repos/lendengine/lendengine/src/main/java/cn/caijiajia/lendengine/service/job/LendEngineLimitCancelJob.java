package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.bo.BizFlowRestoreInfo;
import cn.caijiajia.lendengine.service.loan.BizFlowRestoreService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * bizflow 卡额度 修复job
 *
 * @author 郭永康
 * @date 2024/10/31 下午5:59
 */
@Slf4j
@JobInfo(jobName = "lendEngineLimitCancelJob")
public class LendEngineLimitCancelJob extends JobExecutor {

    @Autowired
    private BizFlowRestoreService bizFlowRestoreService;

    @Override
    public JobResult execute(String data) {
        log.info("lendEngineLimitCancelJob execute:{}", data);
        BizFlowRestoreInfo bizFlowRestoreInfo = JSON.parseObject(data, BizFlowRestoreInfo.class);
        bizFlowRestoreService.cancelLimit(bizFlowRestoreInfo);
        return JobResult.success();
    }

}
