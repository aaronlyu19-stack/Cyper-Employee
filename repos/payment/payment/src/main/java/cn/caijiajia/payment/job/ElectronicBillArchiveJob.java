package cn.caijiajia.payment.job;

import cn.caijiajia.payment.common.enums.ArchiveStatusEnum;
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
 * 电子回单推送档案定时任务
 *
 * @author Chongming Zhou
 */
@Slf4j
@JobInfo(jobName = "electronicBillArchiveJob")
@RequiredArgsConstructor
public class ElectronicBillArchiveJob extends JobExecutor {

    private final AccountElectronicBillServiceImpl accountElectronicBillService;

    @Override
    public JobResult execute(String externalData) {
        Date startDate;
        Date endDate;
        String status = ArchiveStatusEnum.READY.name();

        if (StringUtils.isEmpty(externalData)) {
            startDate = DateUtil.beginOfDay(DateUtil.yesterday());
            endDate = DateUtil.endOfDay(DateUtil.yesterday());
        } else {
            String[] args = externalData.split(StringPool.COMMA);
            if (args.length < 2) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "参数格式异常！");
            }

            startDate = DateUtil.parse(args[0], DatePattern.NORM_DATE_PATTERN).toJdkDate();
            endDate = DateUtil.parse(args[1], DatePattern.NORM_DATE_PATTERN).toJdkDate();
            if (args.length >= 3) {
                status = args[2];
            }
        }

        log.info("电子回单推送档案任务执行参数 startDate:{}, endDate:{}, status:{}", startDate, endDate, status);
        accountElectronicBillService.pushElectronicBills(startDate, endDate, status);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
