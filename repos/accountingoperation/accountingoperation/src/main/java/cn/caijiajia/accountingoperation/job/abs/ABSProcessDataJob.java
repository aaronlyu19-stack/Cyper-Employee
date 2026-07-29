package cn.caijiajia.accountingoperation.job.abs;

import cn.caijiajia.accountingoperation.util.AccountingOperationUtil;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobResult;

import java.util.Date;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/28 15:34
 */

  abstract public class ABSProcessDataJob extends JobExecutor {

    @Override
    public JobResult execute(String externalData) {
        Integer limit = AccountingOperationUtil.getLimit(externalData);
        String dealDate = DateUtil.convert2Str(new Date(), DateUtil.DATE_FORMAT_WITH_HYPHEN);
        handleAbsData(dealDate, limit);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    abstract public void handleAbsData(String dealDate, Integer limit);

}
