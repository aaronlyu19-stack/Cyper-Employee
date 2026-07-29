package cn.caijiajia.fundcore.job.debt.zctrust;


import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.job.ZCTRUSTLoanInfoUploadService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * zctrust借据信息文件上传
 *
 * @author huchen
 * @date 2025/08/28
 */
@Slf4j
@JobInfo(jobName = "zctrustLoanInfoFileUploadJob")
public class ZCTRUSTLoanInfoFileUploadJob extends JobExecutor {

    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private ZCTRUSTLoanInfoUploadService service;
    @Autowired
    private Configs configs;
    private static final String DEBT_TRANSFER_CONFIRM_FILE_PREFIX = "DEBT_TRANSFER_CONFIRM_FILE";
    private static final String FILE_NAME = "zctrust/loan/info/%s";

    @Override
    public JobResult execute(String externalData) {
        if (Strings.isNullOrEmpty(externalData)) {
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "参数不能为空");
        }
        try {
            Map map = JSON.parseObject(externalData, Map.class);
            String bank = map.get("bank").toString();
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            Map<String, List<String>> workDayMap = configs.getWorkDayMap();
            List<String> workDayList = workDayMap.get(String.valueOf(DateUtils.getYear(new Date())));
            if (CollectionUtils.isEmpty(workDayList)) {
                log.info("工作日为空");
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "工作日参数不能为空");
            }
            if (!workDayList.contains(DateUtils.getDate(new Date()))) {
                log.info("今天不是工作日，没有债转确认文件，上传一个空文件");
                service.uploadEmptyFile(String.format(FILE_NAME, DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD)));
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }
            // 判断债转确认文件是否处理完成
            if (!redisSerivce.hasKey(buildRedisKey())) {
                return JobResult.success();
            }
            log.info("开始处理中诚信托借据信息文件");
            service.executeJob();
            return JobResult.success();
        } catch (Exception e) {
            log.warn("ZCTRUSTLoanInfoFileUploadJob,execute,{}", externalData, e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "generate debt file error: " + e.getMessage());
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 构建redis密钥
     *
     * @return {@link String }
     */
    private String buildRedisKey() {
        return String.join("_", BankEnum.ZCTRUST.name(), DEBT_TRANSFER_CONFIRM_FILE_PREFIX,
                new DateTime().toString("yyyyMMdd"));
    }
}
