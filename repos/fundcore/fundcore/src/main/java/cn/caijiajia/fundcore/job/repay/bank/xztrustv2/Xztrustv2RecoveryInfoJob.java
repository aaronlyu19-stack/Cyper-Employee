package cn.caijiajia.fundcore.job.repay.bank.xztrustv2;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.standard.Xztrustv2VoucherFileService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * @author liuhai
 * @Date : 2024/5/28
 */
@Slf4j
@JobInfo(jobName = "xztrustv2RecoveryInfoJob")
public class Xztrustv2RecoveryInfoJob extends JobExecutor {
    @Autowired
    private Xztrustv2VoucherFileService xztrustv2VoucherFileService;

    @Override
    public JobResult execute(String json) {
        try {
            Xztrustv2RecoveryDto xztrustv2RecoveryDto = JSONObject.toJavaObject(JSONObject.parseObject(json), Xztrustv2RecoveryDto.class);
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.XZTRUSTV2.name());
            Date generateDate;
            if (StringUtils.isNotBlank(json)) {
                generateDate = DateTime.now().minusDays(1).withTimeAtStartOfDay().toDate();
                xztrustv2VoucherFileService.createRecoveryFileToBank(generateDate,xztrustv2RecoveryDto.getAssetId());
            }
            if (StringUtils.isNotBlank(json) && xztrustv2RecoveryDto.getTargetDate() != null) {
                generateDate = DateUtils.stringToDate(xztrustv2RecoveryDto.getTargetDate(), DateStyle.YYYYMMDD);
                xztrustv2VoucherFileService.createRecoveryFileToBank(generateDate,xztrustv2RecoveryDto.getAssetId());
            }
            if (StringUtils.isNotBlank(json) && xztrustv2RecoveryDto.getStartDate() != null && xztrustv2RecoveryDto.getEndDate() != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
                LocalDate startDate = LocalDate.parse(xztrustv2RecoveryDto.getStartDate(), formatter);
                LocalDate endDate = LocalDate.parse(xztrustv2RecoveryDto.getEndDate(), formatter);
                // 循环获取每天的日期并输出
                LocalDate currentDate = startDate;
                while (!currentDate.isAfter(endDate)) {
                    log.info("西藏信托循环执行追偿文件日期为" + currentDate.format(formatter));
                    xztrustv2VoucherFileService.createRecoveryFileToBank(Date.from(currentDate.atStartOfDay(ZoneId.systemDefault()).toInstant()),xztrustv2RecoveryDto.getAssetId());
                    currentDate = currentDate.plusDays(1);
                }
            }
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.info("西藏信托追偿文件生成job执行一场" + e.getMessage());
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
