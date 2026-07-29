package cn.caijiajia.fundcore.job.debt;

import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.debt.DebtOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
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
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.BIZ_FLOW_RESTORE_REDIS_SUFFIX;

/**
 * 债转确认文件解析
 */
@Slf4j
@JobInfo(jobName = "debtTransferConfirmFileHandlerJob")
public class DebtTransferConfirmFileHandlerJob extends JobExecutor {

    @Autowired
    private DebtOrderService debtOrderService;

    @Autowired
    private Configs configs;

    @Autowired
    private RedisSerivce redisSerivce;

    private static final String DEBT_TRANSFER_CONFIRM_FILE_PREFIX = "DEBT_TRANSFER_CONFIRM_FILE";

    @Override
    public JobResult execute(String externalData) {
        if (Strings.isNullOrEmpty(externalData)) {
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "参数不能为空");
        }

        try {

            Map map = JSON.parseObject(externalData, Map.class);
            String bank = map.get("bank").toString();
            Map debtConfig = JSON.parseObject(configs.getBankProperties().get(bank).get("debtConfig").toString(), Map.class);
            DbKeyThreadlocalStore.setBankThreadLocal(bank);

            Date executeDate = DateTime.now().toDate();
            if (map.containsKey("execDate")) {
                executeDate = DateUtils.stringToDate(map.get("execDate").toString(), DateStyle.YYYYMMDD);
            }
            String assetId = "XZTRUSTV2_8";
            if (map.containsKey("assetId")) {
                assetId = map.get("assetId").toString();
            }

            String bucketName;
            String ossPath;

            String debtTransferDateStr = DateUtils.dateToString(executeDate, DateStyle.YYYYMMDD);
            if (map.containsKey("bucketName") && map.containsKey("ossPath")) {
                bucketName = map.get("bucketName").toString();
                ossPath = String.format(map.get("ossPath").toString(), debtTransferDateStr);
            } else {
                bucketName = debtConfig.get("confirmFileBucketName").toString();
                ossPath = String.format(debtConfig.get("confirmFileOssPath").toString(), debtTransferDateStr);
            }

            String debtTransferInBank = debtConfig.get("debtTransferInBank").toString();
            String debtTransferInAssetId = debtConfig.get("debtTransferInAssetId").toString();
            debtOrderService.debtTransferConfirmationProcessor(debtTransferInBank, debtTransferInAssetId,
                    bucketName, ossPath, executeDate);
            // 确认文件完成以后 设置redis 缓存 后面推送中诚借据信息
            redisSerivce.set(buildRedisKey(), "1", 1, TimeUnit.DAYS);
            return JobResult.success();
        } catch (Exception e) {
            log.warn("DebtTransferConfirmFileHandlerJob,execute,{}", externalData, e);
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
