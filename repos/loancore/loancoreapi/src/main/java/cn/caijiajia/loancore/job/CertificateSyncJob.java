package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.component.service.CertificateService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * 凭证同步
 *
 * @author wangzhicheng
 **/
@Slf4j
@JobInfo(jobName = "certificateSyncJob")
public class CertificateSyncJob extends JobExecutor {

    @Autowired
    private CertificateService certificateService;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            // 分片信息
            Integer shardingItem = Optional.ofNullable(shardingContext.getShardingItem()).orElse(0);
            Integer shardingTotal = Optional.ofNullable(shardingContext.getShardingTotal()).orElse(1);
            certificateService.syncCertificates(
                    shardingItem,
                    shardingTotal,
                    Integer.valueOf(externalData)
            );
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
