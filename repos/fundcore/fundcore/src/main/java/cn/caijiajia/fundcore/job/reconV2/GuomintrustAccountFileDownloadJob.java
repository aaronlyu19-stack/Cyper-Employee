package cn.caijiajia.fundcore.job.reconV2;

import cn.caijiajia.fundcore.service.recon.download.GuomintrustAccountFileDownloadService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 国民信托通联对账文件下载job
 */
@Slf4j
@JobInfo(jobName = "guomintrustAccountFileDownloadJob")
public class GuomintrustAccountFileDownloadJob extends JobExecutor {

    @Autowired
    private GuomintrustAccountFileDownloadService guomintrustAccountFileDownloadService;

    @Override
    public JobResult execute(String externalData) {
        try {
            String tradeDate = StringUtils.isNotBlank(externalData)
                    ? externalData
                    : DateUtils.dateToString(DateTime.now().plusDays(-1).toDate(), DateStyle.YYYYMMDD);
            log.info("国民信托对账文件下载job开始执行, tradeDate={}", tradeDate);
            guomintrustAccountFileDownloadService.download(tradeDate);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("国民信托对账文件下载job执行失败, externalData={}", externalData, e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
    }
}
