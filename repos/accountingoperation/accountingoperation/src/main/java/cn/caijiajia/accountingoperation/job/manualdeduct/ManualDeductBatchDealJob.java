package cn.caijiajia.accountingoperation.job.manualdeduct;

import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductBatchService;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @program: accountingoperation-parent
 * @description: 批量处理流程
 * @author: moruihai
 * @create: 2021-08-13 14:48
 **/

@Slf4j
@JobInfo(jobName = "manualDeductBatchDealJob")
public class ManualDeductBatchDealJob extends JobExecutor {
    @Autowired
    private ManualDeductBatchService manualDeductBatchService;

//    @Override
//    public JobResult execute(String extData) {
//        manualDeductBatchService.batchSubmit(extData);
//
//    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData){
        manualDeductBatchService.batchSubmit(shardingContext.getShardingTotal(),
                shardingContext.getShardingItem(), externalData);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
