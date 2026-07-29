package cn.caijiajia.accountingoperation.job.tag;

import cn.caijiajia.accountingoperation.service.tagbatch.TagBatchService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 资产打标批次号合并为一个
 * 入参：【新批次号,备注】
 * create date: 2020/10/22
 * @author yuzhimin
 */
@Slf4j
@JobInfo
public class TagBatchNoMergeJob extends JobExecutor {

    @Autowired
    private TagBatchService tagBatchService;

    @Override
    public JobResult execute(String externalData) {
        try {
            tagBatchService.mergeBatchNo(externalData);
        } catch (Exception e) {
            log.error("job执行失败",e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
