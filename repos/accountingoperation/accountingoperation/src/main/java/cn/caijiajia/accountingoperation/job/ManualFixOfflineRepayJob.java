package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.service.offlinerepay.ManualFixOfflineRepayService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * date 2019/12/12
 * time 上午10:00
 * 线下还款工单销账明细job
 * @author lilongsheng
 */
@Slf4j
@JobInfo
public class ManualFixOfflineRepayJob extends JobExecutor {
    @Autowired
    private ManualFixOfflineRepayService manualFixOfflineRepayService;

    @Override
    public JobResult execute(String workNos) {
        //  "workOrderNo,workOrderNo,***"
        manualFixOfflineRepayService.fixOfflineRepayAmount(workNos, ChargeSubTypeEnum.OFFLINE_REPAY_WORK);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
