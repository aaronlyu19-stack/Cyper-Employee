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
 * bizflow 卡在风控审核 修复job
 *
 * @author 郭永康
 * @date 2024/10/31 下午5:59
 */
@Slf4j
@JobInfo(jobName = "lendEngineLoanAuditRestoreJob")
public class LendEngineLoanAuditRestoreJob extends JobExecutor {

    @Autowired
    private BizFlowRestoreService bizFlowRestoreService;

    @Override
    public JobResult execute(String data) {
        log.info("lendEngineLoanAuditRestoreJob execute:{}", data);
        BizFlowRestoreInfo bizFlowRestoreInfo = JSON.parseObject(data, BizFlowRestoreInfo.class);
        bizFlowRestoreService.loanAuditRestore(bizFlowRestoreInfo);
        return JobResult.success();
    }

}
