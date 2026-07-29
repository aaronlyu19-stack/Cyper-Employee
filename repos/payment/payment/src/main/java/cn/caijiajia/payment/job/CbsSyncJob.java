package cn.caijiajia.payment.job;

import cn.caijiajia.payment.bo.cbs.CbsSyncJobParams;
import cn.caijiajia.payment.service.cbs.CbsSyncService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * CBS联行号数据同步Job
 * 定时从外部渠道同步联行号数据到本地数据库
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Slf4j
@Service
@JobInfo(jobName = "cbsSyncJob")
public class CbsSyncJob extends JobExecutor {

    @Autowired
    private CbsSyncService cbsSyncService;

    /**
     * 执行CBS联行号同步任务
     *
     * @param externalData Job外部参数，JSON格式的CbsSyncJobParams
     * @return Job执行结果，包含执行状态码和消息
     */
    @Override
    public JobResult execute(String externalData) {
        log.info("CBS联行号同步Job开始执行，externalData={}", externalData);

        try {
            // 解析Job参数
            CbsSyncJobParams params = parseParams(externalData);

            // 执行同步
            int totalCount = cbsSyncService.executeSync(params);

            log.info("CBS联行号同步Job执行完成，共同步{}条数据", totalCount);
            return new JobResult(JobCodeMessages.SUCCESS_CODE,
                String.format("同步成功，共%d条数据", totalCount));

        } catch (Exception e) {
            log.error("CBS联行号同步Job执行异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE,
                "执行异常: " + e.getMessage());
        }
    }

    /**
     * 解析Job参数
     *
     * @param externalData Job外部参数，JSON格式字符串
     * @return 解析后的Job参数对象
     */
    private CbsSyncJobParams parseParams(String externalData) {
        CbsSyncJobParams params = JSON.parseObject(externalData, CbsSyncJobParams.class);
        log.info("解析Job参数成功: channelType={}, pageSize={}",
            params.getChannelType(), params.getPageSize());
        return params;
    }
}
