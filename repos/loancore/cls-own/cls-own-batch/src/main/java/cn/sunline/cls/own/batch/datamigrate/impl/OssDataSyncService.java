package cn.sunline.cls.own.batch.datamigrate.impl;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.datacatalog.common.resp.CommonResp;
import cn.caijiajia.datacatalog.common.resp.dp.DpTableInfoResp;
import cn.caijiajia.datacatalog.feignclient.DpMetaFeignClient;
import cn.caijiajia.framework.global.GlobalErrorResponseConstants;
import cn.caijiajia.onemeta.common.domain.Table;
import cn.caijiajia.onemeta.feignclient.MetaFeignClient;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import cn.sunline.cls.base.facility.config.DpToOssConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.infrastructure.shared.model.DataMigrateDetail;
import cn.sunline.cls.infrastructure.shared.model.DataMigrateTask;
import cn.sunline.cls.own.batch.datamigrate.BaseDataMigrateService;
import cn.sunline.cls.own.batch.datamigrate.DataMigrateTaskService;
import cn.sunline.cls.own.batch.datamigrate.bo.ClsDataMigrateExternalData;
import cn.sunline.cls.own.batch.datamigrate.bo.DataMigrateContext;
import cn.sunline.cls.own.batch.datamigrate.bo.S3FilesBo;
import cn.sunline.cls.own.batch.datamigrate.enums.*;
import cn.sunline.cls.own.batch.datamigrate.exception.DataMigrateException;
import cn.sunline.cls.own.batch.utils.SchedulerUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * hive数据服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/4
 */
@Service
public class OssDataSyncService extends BaseDataMigrateService {
    private Logger log = LoggerFactory.getLogger(getClass());

    private static final int MAX_WAIT_TASK_COUNT = 500;
    private static final int DEFAULT_THREAD = 10;

    private static final String DP_APP = "dp";

    private static final String SLASH = "/";

    private static final String DP_TABLE_LAST_DML_TIME = "dp.table.last_dml_time";

    private static final String DP_TABLE_MAX_PARTITION = "dp.table.max_partition";

    private static final String DP_TABLE_PARTITIONED = "dp.table.partitioned";

    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;
    @Autowired
    private OssService ossService;
    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;

    @Autowired
    private MetaFeignClient metaFeignClient;
    @Autowired
    private DpMetaFeignClient dpMetaFeignClient;

    @Override
    protected String getDataSource() {
        return DataMigrateDataSource.DP.name();
    }

    @Override
    protected DataMigrateContext exeSyncTask(ClsDataMigrateExternalData clsDataMigrateExternalData) {
        String databaseName = clsDataMigrateExternalData.getDatabaseName();
        String tableName = clsDataMigrateExternalData.getTableName();
        String fields = clsDataMigrateExternalData.getFields();
        Integer thread = clsDataMigrateExternalData.getnThread();
        DataMigrateContext context = new DataMigrateContext();
        DataMigrateTask dataMigrateTask = buildDataMigrateTask(databaseName, tableName, fields);
        try {

            // 加载oss数据
            S3FilesBo s3FilesBo = this.getOssFileList(tableName);
            if (s3FilesBo == null || CollectionUtils.isEmpty(s3FilesBo.getFiles())) {
                throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "hive to oss failed");
            }
            dataMigrateTask.setHandleStatus(DataMigrateTaskStatus.PROCESSING.name());
            dataMigrateTask.setTotalNumber(Math.toIntExact(s3FilesBo.getTotal()));
            dataMigrateTask.setTaskType(clsDataMigrateExternalData.getTaskType());
            dataMigrateTaskService.saveSyncDataTask(dataMigrateTask);
            context.put(DataMigrateContextKey.S3_FILES.getCode(), s3FilesBo);
            context.put(DataMigrateContextKey.THREAD_NUM.getCode(), thread);
        } catch (Exception e) {
            log.warn(String.format("DataMigrate exeSyncTask Exception by databaseName %s and tableName %s", databaseName, tableName), e);
            dealDataMigrateFailed(dataMigrateTask, e);
        }
        context.put(DataMigrateContextKey.DATA_MIGRATE_TASK.getCode(), dataMigrateTask);
        return context;
    }

    @Override
    protected void saveSyncDetail(DataMigrateContext context) {
        if (!context.containsKey(DataMigrateContextKey.DATA_MIGRATE_TASK.getCode())) {
            log.warn("DataMigrate saveSyncDetail ignore by no dataMigrateTask");
            return;
        }
        DataMigrateTask dataMigrateTask = context.getObject(DataMigrateContextKey.DATA_MIGRATE_TASK.getCode(), DataMigrateTask.class);
        try {
            if (DataMigrateTaskStatus.PROCESSING.name().equals(dataMigrateTask.getHandleStatus())) {
                if (!context.containsKey(DataMigrateContextKey.S3_FILES.getCode())) {
                    throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "hive to oss failed");
                }
                S3FilesBo s3FilesBo = context.getObject(DataMigrateContextKey.S3_FILES.getCode(), S3FilesBo.class);
                String fileds = dataMigrateTask.getFileds();
                String[] split = fileds.split(",");
                String delimiter = s3FilesBo.getDelimiter();
                List<String> files = s3FilesBo.getFiles();

                Integer nThread = context.containsKey(DataMigrateContextKey.THREAD_NUM.getCode()) ? context.getIntValue(DataMigrateContextKey.THREAD_NUM.getCode()) : DEFAULT_THREAD;
                SchedulerExt scheduler = this.getSchedulerExt(nThread);
                try {
                    for (String file : files) {
                        SchedulerUtils.scheduler(scheduler, file, f -> {
                            List<Map<String, String>> fileData = getS3FileData(delimiter, f, split);
                            for (Map<String, String> fileDatum : fileData) {
                                DataMigrateDetail dataMigrateDetail = new DataMigrateDetail();
                                dataMigrateDetail.setTaskId(dataMigrateTask.getId());
                                dataMigrateDetail.setBatchNo(fileDatum.get(DataMigrateTableField.BAT_NO.name().toLowerCase()));
                                dataMigrateDetail.setUid(fileDatum.get(DataMigrateTableField.UID.name().toLowerCase()));
                                dataMigrateDetail.setBizKey(fileDatum.get(DataMigrateTableField.BIZ_KEY.name().toLowerCase()));
                                dataMigrateDetail.setDynamicFields(new Gson().toJson(fileDatum));
                                dataMigrateDetail.setHandleStatus(DataMigrateDetailStatus.INIT.name());
                                dataMigrateDetail.setCreatedAt(new Date());
                                dataMigrateDetail.setUpdatedAt(new Date());
                                dataMigrateTaskService.saveSyncDataDetail(dataMigrateDetail);
                            }
                        });
                    }
                } finally {
                    if (scheduler != null) {
                        scheduler.shutdown();
                        scheduler.awaitTermination();
                    }
                }

                // 更新任务状态
                dataMigrateTask.setHandleStatus(DataMigrateTaskStatus.SUCCESS.name());
                dataMigrateTaskService.saveSyncDataTask(dataMigrateTask);
            }
        } catch (Exception e) {
            log.warn(String.format("DataMigrate saveSyncDetail Exception by dataMigrateTask %s", dataMigrateTask.getId()), e);
            dealDataMigrateFailed(dataMigrateTask, e);
        }
    }

    /**
     * 构建数据迁移任务
     *
     * @param databaseName
     * @param tableName
     * @param fields
     * @return
     */
    private DataMigrateTask buildDataMigrateTask(String databaseName, String tableName, String fields) {
        DataMigrateTask dataMigrateTask = new DataMigrateTask();
        dataMigrateTask.setDataSource(this.getDataSource());
        dataMigrateTask.setDbName(databaseName);
        dataMigrateTask.setTableName(tableName);
        dataMigrateTask.setFileds(fields);
        dataMigrateTask.setHandleTime(new Date());
        dataMigrateTask.setCreatedAt(new Date());
        dataMigrateTask.setUpdatedAt(new Date());
        dataMigrateTask.setHandleStatus(DataMigrateTaskStatus.INIT.name());
        return dataMigrateTask;
    }

    /**
     * 获取oss桶下文件列表
     *
     * @param ossTableName
     * @return
     */
    public S3FilesBo getOssFileList(String ossTableName) {

        S3FilesBo s3FilesBo = new S3FilesBo();

        DpToOssConfig dpToOssConfig = loanCoreAppConfig.getDpToOssConfig();
        Optional<String> tableReadyStatus = getTableReadyStatusOSS(ossTableName, dpToOssConfig);
        if(!tableReadyStatus.isPresent()){
            log.info("oss表：{} 信息不存在", ossTableName);
            return null;
        }

        String partition = tableReadyStatus.get();

        String prefix = String.join(SLASH, dpToOssConfig.getFileKey(), ossTableName, partition);

        try {
            AliyunVaultContext.setAccount(dpToOssConfig.getBigdataAccount());
            ObjectListing objectListing = ossService.listObjects(dpToOssConfig.getBucketName(),prefix);
            if (objectListing.getObjectSummaries().isEmpty()) {
                log.info("Oss 表：{} 分区：{} 下无数据", ossTableName, partition);
                return null;
            }

            s3FilesBo.setFiles(objectListing.getObjectSummaries().stream().map(OSSObjectSummary::getKey).collect(Collectors.toList()));
            s3FilesBo.setTotal(objectListing.getObjectSummaries().stream().map(OSSObjectSummary::getSize).count());
            s3FilesBo.setDelimiter(objectListing.getDelimiter());
            log.info("objectListing info,{},{},{}", objectListing.getObjectSummaries(), JSONObject.toJSONString(objectListing), prefix);
        } finally {
            AliyunVaultContext.removeAccount();
        }

        return s3FilesBo;
    }

    private Optional<String> getTableReadyStatusOSS(String ossTableName ,DpToOssConfig dpToOssConfig) {
        if (Boolean.TRUE.equals(dpToOssConfig.getDpDatacatalogFlag())) {
            return queryPartition(dpToOssConfig.getSchema(), ossTableName,dpToOssConfig.getDpDatacatalogEnv());
        }
        Table tableDetail;
        try {
            tableDetail = metaFeignClient.getTableDetail(DP_APP, dpToOssConfig.getSchema(), ossTableName);
        } catch (Exception e) {
            log.error("调用 DP 接口查询表信息失败：ossTableName: " + ossTableName, e);
            return StringUtils.isNotBlank(dpToOssConfig.getAssignedPartition()) ? Optional.of(dpToOssConfig.getAssignedPartition()) : Optional.empty();
        }

        return queryPartition(ossTableName, tableDetail);
    }

    private Optional<String> queryPartition(String schema, String tableName,String env) {
        CommonResp<DpTableInfoResp> dpTableInfoRespCommonResp = dpMetaFeignClient.tableInfo(schema, tableName, env);
        if (dpTableInfoRespCommonResp == null
                || dpTableInfoRespCommonResp.getData() == null) {
            return Optional.empty();
        }
        if(Boolean.TRUE.equals(dpTableInfoRespCommonResp.getData().getPartitioned())){
            return Optional.of(dpTableInfoRespCommonResp.getData().getMaxPartition());
        }
        return Optional.of("");
    }

    private Optional<String> queryPartition(String ossTableName, Table tableDetail){
        Map<String, String> tableProperties = tableDetail.getTableProperties();
        if (MapUtils.isEmpty(tableProperties)) {
//            return Optional.empty();
            // TODO
            return Optional.of("");
        }

        if (Integer.parseInt(tableProperties.get(DP_TABLE_PARTITIONED)) == 0) {
            // 非分区表
            log.info("查询到表：{}，最新更新时间为：{}", ossTableName, tableProperties.get(DP_TABLE_LAST_DML_TIME));
            return Optional.of("");
        }

        // 分区表
        String maxPartition = tableProperties.get(DP_TABLE_MAX_PARTITION);
        log.info("查询到表：{}，最新分区为：{}", ossTableName, maxPartition);

        return Optional.of(maxPartition);

    }

    /**
     * 从s3/oss解析文件数据
     *
     * @param fileAddress
     * @return
     */
    public List<Map<String, String>> getS3FileData(String delimiter, String fileAddress, String[] fieldList) {
        DpToOssConfig dpToOssConfig = loanCoreAppConfig.getDpToOssConfig();
        List<Map<String, String>> s3FileColumns = Lists.newArrayList();
        try {

            InputStream pathIn = getInputStream(dpToOssConfig.getBucketName(), fileAddress,dpToOssConfig);
            s3FileColumns.addAll(this.getS3FileColumns(delimiter, pathIn, fieldList));
        } catch (Exception e) {
            log.error("getS3FileData error,{},{}", fileAddress, e);
        }
        return s3FileColumns;
    }

    /**
     * 获取oss文件行数据
     *
     * @param pathIn
     * @param fieldList
     * @return
     * @throws IOException
     */
    public List<Map<String, String>> getS3FileColumns(String delimiter, InputStream pathIn, String[] fieldList) {

        List<Map<String, String>> s3FileColumns = Lists.newArrayList();

        try {
            InputStreamReader isr = new InputStreamReader(pathIn, StandardCharsets.UTF_8);
            BufferedReader reader = new BufferedReader(isr);
            String line;
            while ((line = reader.readLine()) != null) {
                String[] item = line.split(StringUtils.isEmpty(delimiter) ? "," : delimiter);
                Map<String, String> map = Maps.newHashMap();
                int i = 0;
                for (String field : fieldList) {
                    if (item.length <= i) {
                        break;
                    }
                    map.put(field, item[i]);
                    i++;
                }
                s3FileColumns.add(map);
            }
            pathIn.close();
            isr.close();
            reader.close();
        } catch (Exception e) {
            log.error("getS3FileColumns error", e);
        }
        return s3FileColumns;
    }

    /**
     * 从oss下载文件
     *
     * @param bucketName
     * @param address
     * @return
     */
    private InputStream getInputStream(String bucketName, String address,DpToOssConfig dpToOssConfig) {
        try {
            AliyunVaultContext.setAccount(dpToOssConfig.getBigdataAccount());
            return ossService.downloadFile(bucketName, address);
        } finally {
            AliyunVaultContext.removeAccount();
        }
    }

    /**
     * 构建异步调度对象
     *
     * @param nThread
     * @return
     */
    private SchedulerExt getSchedulerExt(Integer nThread) {
        SchedulerExt scheduler = null;
        if (nThread > 1) {
            scheduler = new SchedulerExt(nThread, MAX_WAIT_TASK_COUNT);
        }
        return scheduler;
    }

    /**
     * 处理数据迁移任务异常
     *
     * @param dataMigrateTask
     * @param e
     */
    private void dealDataMigrateFailed(DataMigrateTask dataMigrateTask, Exception e) {
        if (e instanceof DataMigrateException) {
            DataMigrateException dataMigrateException = (DataMigrateException) e;
            dataMigrateTask.setComment(dataMigrateException.getMessage());
        } else {
            dataMigrateTask.setComment(StringUtils.left(e.getMessage(), 400));
        }
        dataMigrateTask.setHandleStatus(DataMigrateTaskStatus.FAILED.name());
        dataMigrateTaskService.saveSyncDataTask(dataMigrateTask);
    }

}
