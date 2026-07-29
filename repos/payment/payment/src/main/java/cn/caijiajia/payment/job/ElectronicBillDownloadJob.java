package cn.caijiajia.payment.job;

import cn.caijiajia.payment.service.account.impl.AccountElectronicBillServiceImpl;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import jodd.util.StringPool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

/**
 * ElectronicBillDownloadJob
 *
 * @author Chongming Zhou
 */
@Slf4j
@JobInfo(jobName = "electronicBillDownloadJob")
@RequiredArgsConstructor
public class ElectronicBillDownloadJob extends JobExecutor {

    private final AccountElectronicBillServiceImpl accountElectronicBillService;


    @Override
    public JobResult execute(String externalData) {
        Date startDate;
        Date endDate;

        if (StringUtils.isEmpty(externalData)) {
            startDate = DateUtil.beginOfDay(DateUtil.yesterday());
            endDate = DateUtil.endOfDay(DateUtil.yesterday());

        } else {
            String[] args = externalData.split(StringPool.COMMA);
            if (args.length < 3) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "参数格式异常！");
            }

            startDate = DateUtil.parse(args[0], DatePattern.NORM_DATE_PATTERN).toJdkDate();
            endDate = DateUtil.parse(args[1], DatePattern.NORM_DATE_PATTERN).toJdkDate();
        }

        log.info("回执单任务执行参数 startDate:{}, endDate:{}", startDate, endDate);
        accountElectronicBillService.downloadElectronicBills(startDate, endDate);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
