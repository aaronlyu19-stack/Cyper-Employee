package cn.caijiajia.channelcoreapi.api.job;

import cn.caijiajia.channelcoreapi.common.datafix.impl.MZYHLendRecordSyncService;
import cn.caijiajia.channelcoreapi.domain.file.LendRecordSyncBO;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * <p>
 * Copyright (C) 2025/12/23 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/12/23 11:35
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 同步借款记录状态
 * @datetime 2025/12/23 11:35
 **/
@Slf4j
@JobInfo(jobName = "syncLendRecordJob")
public class SyncLendRecordJob extends JobExecutor {
    @Autowired
    private MZYHLendRecordSyncService lendRecordSyncService;

    @Override
    public JobResult execute(String externalData) {
        try {
            LendRecordSyncBO lendRecordSyncBO = Optional.ofNullable(externalData)
                    .filter(StringUtils::isNotBlank)
                    .map(data -> JSON.parseObject(data, LendRecordSyncBO.class))
                    .orElse(new LendRecordSyncBO());
            log.info("开始执行借款记录同步, 参数={}", lendRecordSyncBO);
            lendRecordSyncService.execute(lendRecordSyncBO);
            log.info("同步借款记录状态任务执行成功");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("同步借款记录状态任务执行失败, externalData={}, error={}", externalData, e.getMessage(), e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
    }
}
