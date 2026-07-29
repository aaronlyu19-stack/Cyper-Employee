package cn.caijiajia.payment.job;

import cn.caijiajia.payment.service.paychannel.baofoo.service.share.BaofooShareBillService;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * Created by huchaofeng on 2017/8/4.
 */
@JobInfo(jobName = "baofooSyncShareBillJob")
public class BaofooSyncShareBillJob extends JobExecutor {

    @Autowired
    private BaofooShareBillService baofooShareBillService;

    @Override
    public JobResult execute(String dateStr) {
        if (StringUtils.isBlank(dateStr)) {
            dateStr = DateUtil.dateToString(DateUtil.getYesterday(),"yyyy-MM-dd");
        }
        baofooShareBillService.syncShareBillStatus(dateStr);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
