package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.batch.fmbank.CycfcRepayPushService;
import cn.caijiajia.fundcore.service.fundcore.batch.fmbank.FmbankRepayPushService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 线下补推还款明细job
 */
@Slf4j
@JobInfo(jobName = "fmbankRepayPushJob")
public class FmbankRepayPushJob extends FundcoreJobExecutor {
    @Autowired
    private FmbankRepayPushService fmbankRepayPushService;
    @Autowired
    private CycfcRepayPushService cycfcRepayPushService;

    @Override
    protected void executeInternal(String externalData) {
        Date date;
        if (StringUtils.isNotBlank(externalData)) {
//            cycfcRepayPushService.execute(externalData);
//            date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDDHHMMSS);
//            fmbankRepayPushService.execute(date);
            if (externalData.contains(",")) {
                String[] reqParams = externalData.split(",");
                for (String reqParam : reqParams) {
                    fmbankRepayPushService.executeTwo(reqParam);
                }
            } else {
                fmbankRepayPushService.executeTwo(externalData);
            }
        }
    }
}
