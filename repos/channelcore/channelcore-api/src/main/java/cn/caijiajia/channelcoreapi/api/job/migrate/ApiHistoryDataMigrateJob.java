package cn.caijiajia.channelcoreapi.api.job.migrate;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.utils.SchedulerUtils;
import cn.caijiajia.channelcoreapi.domain.migrate.ApiHistoryDataMigrateBO;
import cn.caijiajia.channelcoreapi.integration.oss.OssDelegator;
import cn.caijiajia.channelcoreapi.service.file.OssService;
import cn.caijiajia.channelcoreapi.service.migrate.ApiHistoryDataMigrateService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Api历史数据迁移任务
 *
 * @author liuchenglong
 * @date 2025-08-20 10:56
 */
@Slf4j
@JobInfo
public class ApiHistoryDataMigrateJob extends JobExecutor {

    @Autowired
    private OssService ossService;
    @Autowired
    private OssDelegator ossDelegator;
    @Autowired
    private ApiHistoryDataMigrateService apiHistoryDataMigrateService;

    /**
     * OSS账号
     */
    private static final String OSS_ACCOUNT = "bigdata";

    /**
     * OSS文件每行对应字段示列
     */
    private static final List<String> FIELD_FORMAT_SAMPLE_LIST =
            Arrays.asList(
                    "channel",
                    "uid"
            );

    @Override
    public JobResult execute(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            return new JobResult(JobCodeMessages.PREPARE_EXEC_ERROR_CODE, "入参不能为空");
        }
        ApiHistoryDataMigrateBO historyDataMigrateBO = JSON.parseObject(externalData, ApiHistoryDataMigrateBO.class);
        ValidateUtil.validate(historyDataMigrateBO);
        downloadApiHistoryDataAndMigrate(historyDataMigrateBO);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void downloadApiHistoryDataAndMigrate(ApiHistoryDataMigrateBO historyDataMigrateBO) {
        ValidateUtil.validate(historyDataMigrateBO);
        String bucketName = historyDataMigrateBO.getBucketName();
        String fileName = historyDataMigrateBO.getFileName();
        List<OSSObjectSummary> ossFileDataList = ossService.getOssFileData(bucketName, fileName);
        if (CollectionUtils.isEmpty(ossFileDataList)) {
            log.info("api 渠道迁移 文件不存在，bucketName:{}, fileName:{}", bucketName, fileName);
            return;
        }

        // 使用SchedulerExt创建线程池
        SchedulerExt schedulerExt = new SchedulerExt(
                historyDataMigrateBO.getExecuteThreadNum(),
                historyDataMigrateBO.getMaxWaitTaskCount()
        );

        for (OSSObjectSummary ossFileData : ossFileDataList) {
            handleApiMigrateOssFile(ossFileData, historyDataMigrateBO, schedulerExt);
        }
    }

    private void handleApiMigrateOssFile(OSSObjectSummary ossFileData, ApiHistoryDataMigrateBO historyDataMigrateBO, SchedulerExt schedulerExt) {
        String bucketName = ossFileData.getBucketName();
        String address = ossFileData.getKey();
        AliyunVaultContext.setAccount(OSS_ACCOUNT);
        try (
                InputStream inputStream = ossDelegator.downloadFile(bucketName, address);
                InputStreamReader isr = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                BufferedReader reader = new BufferedReader(isr);
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT)
        ) {
            for (CSVRecord csvRecord : csvParser) {
                handleCsvRecord(csvRecord, historyDataMigrateBO, schedulerExt);
            }
        } catch (Exception e) {
            throw new ServiceException("api 渠道迁移 read source csv file error", e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    private void handleCsvRecord(CSVRecord csvRecord, ApiHistoryDataMigrateBO historyDataMigrateBO, SchedulerExt schedulerExt) {
        Map<String, String> fieldMap = new HashMap<>(16);
        int csvRecordSize = csvRecord.size();
        long recordNumber = csvRecord.getRecordNumber();
        // 如需扩展，请添加字段，修改FIELD_FORMAT_SAMPLE_LIST
        for (int i = 0; i < FIELD_FORMAT_SAMPLE_LIST.size(); i++) {
            String key = FIELD_FORMAT_SAMPLE_LIST.get(i);
            if (csvRecordSize > i) {
                fieldMap.put(key, csvRecord.get(i));
                continue;
            }
            log.warn("api 渠道迁移 csvRecord 参数缺失，请确认第{}行第{}列参数完整，预期的字段为：{}", recordNumber, i + 1, key);
        }
        String channel = fieldMap.get("channel");
        String uid = fieldMap.get("uid");
        if (StringUtils.isAnyBlank(channel, uid)) {
            log.warn("api 渠道迁移 channel or uid is null 不处理，recordNumber:{}", recordNumber);
            return;
        }

        try {
            SchedulerUtils.scheduler(schedulerExt, () -> apiHistoryDataMigrateService.migrateUser(channel, uid, historyDataMigrateBO));
        } catch (InterruptedException e) {
            log.error("api 渠道迁移 任务提交被中断，channel:{}, uid:{}", channel, uid, e);
            Thread.currentThread().interrupt();
        }
    }

}
