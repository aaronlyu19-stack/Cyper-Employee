package cn.caijiajia.accountingoperation.service.basetask;

import cn.caijiajia.accountingoperation.service.workorder.RepayReverseWorkOrderProcessor;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Name: RepayReverseTask<br>
 * Date: 2018/5/28<br>
 * Time: 上午9:46<br>
 *
 * @author yaocheng
 */
@Component
@JobInfo
public class RepayReverseTask extends JobExecutor {

    @Autowired
    RepayReverseWorkOrderProcessor repayReverseWorkOrderProcessor;

    @Override
    public JobResult execute(String workOrderNo) {
        // task 的逻辑 注意是同步的调用 不是异步的 (所以是在 complete 的过程中
        repayReverseWorkOrderProcessor.sendMsgWith(workOrderNo);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
