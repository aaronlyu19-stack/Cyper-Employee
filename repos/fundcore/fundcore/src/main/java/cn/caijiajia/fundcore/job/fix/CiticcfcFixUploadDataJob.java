package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Created by huangshimin on 2020-06-30.
 *
 *
 */
@Slf4j
@JobInfo(jobName = "citiccfcFixUploadDataJob")
public class CiticcfcFixUploadDataJob extends FundcoreJobExecutor {

    @Autowired
    private CiticcfcFixUploadDataService citiccfcFixUploadDataService;

    @Override
    protected void executeInternal(String externalData) {
        citiccfcFixUploadDataService.uploadFile(externalData);
    }
}
