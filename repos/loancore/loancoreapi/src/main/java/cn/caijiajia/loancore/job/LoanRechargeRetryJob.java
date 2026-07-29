package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.common.constant.CommonSymbolConstant;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.service.income.FileIncomeService;
import cn.caijiajia.loancore.loancorebatch.context.LoanRechargeRetryContext;
import cn.caijiajia.loancore.loancorebatch.datamigrate.bo.ClsDataMigrateExternalData;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.Optional;

/**
 * 账务回灌重试调度
 *
 * @author wangzhicheng
 **/
@Slf4j
@JobInfo(jobName = "loanRechargeRetryJob")
public class LoanRechargeRetryJob extends JobExecutor {

    @Autowired
    private FileIncomeService fileIncomeService;

    @Override
    public JobResult execute(String externalData) {
        log.info("开始执行账务文件回灌清批重跑任务, 任务参数：{}", externalData);
        LoanRechargeRetryContext retryContext = Optional
                .ofNullable(externalData)
                .filter(StringUtils::isNotBlank)
                .map(data -> new Gson().fromJson(data, LoanRechargeRetryContext.class))
                .orElse(new LoanRechargeRetryContext());
        fileIncomeService.scheduleRetryFailFile(
                buildBatchNo(
                        retryContext.getBatchNo(),
                        retryContext.getSource(),
                        retryContext.getBatchNoSuffix()
                ),
                retryContext.getDeleteFlag(),
                retryContext.getSourceStatus()
        );
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 构建批次号
     *
     * @param batchNo 批次号
     * @param source 来源
     * @param batchNoSuffix 批次号后缀
     * @return
     */
    private String buildBatchNo(String batchNo,
                                String source,
                                String batchNoSuffix) {
        String day = DateUtil.convertString(
                LocalDate.now().minusDays(1),
                DateUtil.YYYY_MM_DD
        );
        return Optional
                .ofNullable(batchNo)
                .orElse(StringUtils.join(
                        source,
                        CommonSymbolConstant.DASH,
                        day,
                        batchNoSuffix
                ));
    }
}
