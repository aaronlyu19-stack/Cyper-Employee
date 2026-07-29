package cn.caijiajia.hbloandeal.job;

import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;

/**
 * 删除缓存订单job
 *
 * @author: 黄昊
 * @date: 2025/8/14 5:39 PM
 */
@JobInfo
@Slf4j
public class DeleteCacheOrderJob extends JobExecutor {

    @Resource
    private CacheService cacheService;

    @Override
    public JobResult execute(String s) {
        if (StringUtils.isBlank(s)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        try {
            String[] deleteKeys = s.split(",");
            cacheService.delete(deleteKeys);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("execute deleteCacheOrderJob fail", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
    }
}
