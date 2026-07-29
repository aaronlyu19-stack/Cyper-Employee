package cn.caijiajia.loancore.loancorebatch.datamigrate.migrate.impl;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.OSSObjectSummary;
import cn.caijiajia.cloud.service.oss.api.model.ObjectListing;
import cn.caijiajia.datacatalog.common.resp.CommonResp;
import cn.caijiajia.datacatalog.common.resp.dp.DpTableInfoResp;
import cn.caijiajia.datacatalog.feignclient.DpMetaFeignClient;
import cn.caijiajia.framework.global.GlobalErrorResponseConstants;
import cn.caijiajia.loancore.common.type.LogMonitorKeyEnum;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.DataMigrateConfig;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.monitor.LogMonitorService;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateTaskDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.datamigrate.SchedulerUtils;
import cn.caijiajia.loancore.loancorebatch.datamigrate.bo.ClsDataMigrateExternalData;
import cn.caijiajia.loancore.loancorebatch.datamigrate.bo.DataMigrateContext;
import cn.caijiajia.loancore.loancorebatch.datamigrate.bo.FilesBo;
import cn.caijiajia.loancore.loancorebatch.datamigrate.enums.*;
import cn.caijiajia.loancore.loancorebatch.datamigrate.exception.DataMigrateException;
import cn.caijiajia.loancore.loancorebatch.datamigrate.migrate.BaseDataMigrateService;
import cn.caijiajia.loancore.loancorebatch.datamigrate.migrate.DataMigrateTaskService;
import cn.caijiajia.onemeta.common.domain.Table;
import cn.caijiajia.onemeta.feignclient.MetaFeignClient;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
@Slf4j
public class OssDataSyncService extends BaseDataMigrateService {
    private static final int MAX_WAIT_TASK_COUNT = 500;
    private static final Integer DEFAULT_THREAD = 10;

    private static final String DP_APP = "dp";

    private static final String SLASH = "/";

    private static final String DP_TABLE_LAST_DML_TIME = "dp.table.last_dml_time";

    private static final String DP_TABLE_MAX_PARTITION = "dp.table.max_partition";

    private static final String DP_TABLE_PARTITIONED = "dp.table.partitioned";

    @Autowired
    private Configs configs;
    @Autowired
    private OssService ossService;
    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;
    @Autowired
    private LogMonitorService logMonitorService;
    @Autowired
    private MetaFeignClient metaFeignClient;
    @Autowired
    private DpMetaFeignClient dpMetaFeignClient;

    @Override
    protected String getDataSource() {
        return DataMigrateDataSource.DP.name();
    }

    @Override
    protected DataMigrateContext exeSyncTask(ClsDataMigrateExternalData externalData) {
        String databaseName = externalData.getDatabaseName();
        String tableName = externalData.getTableName();
        String fields = externalData.getFields();
        Integer thread = externalData.getNThread() != null? externalData.getNThread() : DEFAULT_THREAD;
        String batchNo = externalData.getBatchNo() != null ? externalData.getBatchNo() : DateUtil.convertString(LocalDate.now().minusDays(1),"yyyyMMdd");
        DataMigrateContext context = new DataMigrateContext();
        DataMigrateTaskDO dataMigrateTask = buildDataMigrateTask(databaseName, tableName, fields);
        try {
            // 加载oss数据
            FilesBo filesBo = this.getOssFileList(tableName);
            if (filesBo == null || CollectionUtils.isEmpty(filesBo.getFiles())) {
                throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "hive to oss failed");
            }
            filesBo.setDelimiter(externalData.getDelimiter());
            dataMigrateTask.setHandleStatus(DataMigrateTaskStatus.PROCESSING.name());
            dataMigrateTask.setTotalNumber(Math.toIntExact(filesBo.getTotal()));
            ExceptionUtils.checkNotNull(TaskType.valueOf(externalData.getTaskType()), String.format("taskType %s 不存在", externalData.getTaskType()));
            dataMigrateTask.setTaskType(externalData.getTaskType());
            dataMigrateTaskService.saveSyncDataTask(dataMigrateTask);
            context.put(DataMigrateContextKey.FILES.getCode(), filesBo);
            context.put(DataMigrateContextKey.THREAD_NUM.getCode(), thread);
            context.put(DataMigrateContextKey.BATCH_NO.getCode(), batchNo);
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
        DataMigrateTaskDO dataMigrateTask = context.getObject(DataMigrateContextKey.DATA_MIGRATE_TASK.getCode(), DataMigrateTaskDO.class);
        try {
            if (DataMigrateTaskStatus.PROCESSING.name().equals(dataMigrateTask.getHandleStatus())) {
                if (!context.containsKey(DataMigrateContextKey.FILES.getCode())) {
                    throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, "hive to oss failed");
                }
                FilesBo filesBo = context.getObject(DataMigrateContextKey.FILES.getCode(), FilesBo.class);
                String fileds = dataMigrateTask.getFileds();
                String[] split = fileds.split(",");
                String delimiter = filesBo.getDelimiter();
                List<String> files = filesBo.getFiles();

                Integer nThread = context.containsKey(DataMigrateContextKey.THREAD_NUM.getCode()) ? context.getIntValue(DataMigrateContextKey.THREAD_NUM.getCode()) : DEFAULT_THREAD;
                String batchNo = context.getString(DataMigrateContextKey.BATCH_NO.getCode());
                SchedulerExt scheduler = this.getSchedulerExt(nThread);
                try {
                    for (String file : files) {
                        SchedulerUtils.scheduler(scheduler, file, f -> saveFileData(delimiter, f, split, dataMigrateTask, batchNo));
                    }
                } catch (DataMigrateException e) {
                    log.error("saveFileData error", e);
                    throw e;
                }  catch (Throwable e) {
                    throw e;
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

    private void saveMigrateDetail(Map<String, String> fileDatum, DataMigrateTaskDO dataMigrateTask) {
        DataMigrateDetailDO dataMigrateDetail = new DataMigrateDetailDO();
        dataMigrateDetail.setTaskId(dataMigrateTask.getId());
        dataMigrateDetail.setBatchNo(fileDatum.get(DataMigrateTableField.BAT_NO.name().toLowerCase()));
        dataMigrateDetail.setUid(fileDatum.get(DataMigrateTableField.UID.name().toLowerCase()));
        dataMigrateDetail.setBizKey(fileDatum.get(DataMigrateTableField.BIZ_KEY.name().toLowerCase()));
        dataMigrateDetail.setDynamicFields(new Gson().toJson(fileDatum));
        dataMigrateDetail.setHandleStatus(DataMigrateDetailStatus.INIT.name());
        dataMigrateDetail.setJpaVersion(0);
        dataMigrateTaskService.saveSyncDataDetail(dataMigrateDetail);
    }

    /**
     * 构建数据迁移任务
     *
     * @param databaseName
     * @param tableName
     * @param fields
     * @return
     */
    private DataMigrateTaskDO buildDataMigrateTask(String databaseName, String tableName, String fields) {
        DataMigrateTaskDO dataMigrateTask = new DataMigrateTaskDO();
        dataMigrateTask.setDataSource(this.getDataSource());
        dataMigrateTask.setDbName(databaseName);
        dataMigrateTask.setTableName(tableName);
        dataMigrateTask.setFileds(fields);
        dataMigrateTask.setHandleTime(LocalDateTime.now());
        dataMigrateTask.setHandleStatus(DataMigrateTaskStatus.INIT.name());
        dataMigrateTask.setJpaVersion(0);
        return dataMigrateTask;
    }

    /**
     * 获取oss桶下文件列表
     *
     * @param ossTableName
     * @return
     */
    public FilesBo getOssFileList(String ossTableName) {

        FilesBo filesBo = new FilesBo();

        DataMigrateConfig dataMigrateConfig = configs.getDataMigrateConfig();
        // 小贷环境无onemeta应用，无法获取分区信息，暂不实现分区表逻辑
//        Optional<String> tableReadyStatus = getTableReadyStatusOSS(ossTableName, dataMigrateConfig);
//        if(!tableReadyStatus.isPresent()){
//            log.info("oss表：{} 信息不存在", ossTableName);
//            return null;
//        }

//        String partition = tableReadyStatus.get();
//        String prefix = String.join(SLASH, dataMigrateConfig.getFileKey(), ossTableName, partition);
        String prefix = String.join(SLASH, dataMigrateConfig.getFileKey(), ossTableName);

        try {
            AliyunVaultContext.setAccount(dataMigrateConfig.getBigdataAccount());
            ObjectListing objectListing = ossService.listObjects(dataMigrateConfig.getBucketName(),prefix);
//            if (objectListing.getObjectSummaries().isEmpty()) {
//                log.info("Oss 表：{} 分区：{} 下无数据", ossTableName, partition);
//                return null;
//            }

            filesBo.setFiles(objectListing.getObjectSummaries().stream().map(OSSObjectSummary::getKey).collect(Collectors.toList()));
            filesBo.setTotal(objectListing.getObjectSummaries().stream().map(OSSObjectSummary::getSize).count());
            filesBo.setDelimiter(objectListing.getDelimiter());
            log.info("objectListing info,{},{},{}", objectListing.getObjectSummaries(), JSONObject.toJSONString(objectListing), prefix);
        } finally {
            AliyunVaultContext.removeAccount();
        }

        return filesBo;
    }

    private Optional<String> getTableReadyStatusOSS(String ossTableName , DataMigrateConfig dataMigrateConfig) {
        if (Boolean.TRUE.equals(dataMigrateConfig.getDpDatacatalogFlag())) {
            return queryPartition(dataMigrateConfig.getSchema(), ossTableName, dataMigrateConfig.getDpDatacatalogEnv());
        }
        Table tableDetail;
        try {
            tableDetail = metaFeignClient.getTableDetail(DP_APP, dataMigrateConfig.getSchema(), ossTableName);
        } catch (Exception e) {
            log.error("调用 DP 接口查询表信息失败：ossTableName: " + ossTableName, e);
            return StringUtils.isNotBlank(dataMigrateConfig.getAssignedPartition()) ? Optional.of(dataMigrateConfig.getAssignedPartition()) : Optional.empty();
        }

        return queryPartition(ossTableName, tableDetail);
    }

    private Optional<String> queryPartition(String schema, String tableName, String env) {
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
     * @param dataMigrateTask
     * @param batchNo
     * @return
     */
    public void saveFileData(String delimiter, String fileAddress, String[] fieldList, DataMigrateTaskDO dataMigrateTask, String batchNo) {
        DataMigrateConfig dataMigrateConfig = configs.getDataMigrateConfig();
        try {
            InputStream pathIn = getInputStream(dataMigrateConfig.getBucketName(), fileAddress, dataMigrateConfig);
            this.saveOssFileColumns(delimiter, pathIn, fieldList, dataMigrateTask, batchNo);
        } catch (DataMigrateException e) {
            log.error("getOssFileData error,{}", fileAddress, e);
            throw e;
        } catch (Exception e) {
            log.error("getOssFileData error,{}", fileAddress, e);
        }
    }

    /**
     * 获取oss文件行数据
     *
     * @param pathIn
     * @param fieldList
     * @param dataMigrateTask
     * @param batchNo
     * @return
     * @throws IOException
     */
    public void saveOssFileColumns(String delimiter, InputStream pathIn, String[] fieldList, DataMigrateTaskDO dataMigrateTask, String batchNo) {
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
                if (!map.get(DataMigrateTableField.BAT_NO.name().toLowerCase()).equals(batchNo)) {
                    String errMsg = String.format("taskType:%s，batch error,except:%s , actual:%s",dataMigrateTask.getTaskType(), batchNo, map.get(DataMigrateTableField.BAT_NO.name().toLowerCase()));
                    logMonitorService.logMonitor(LogMonitorKeyEnum.MIGRATE_DATA_BATCH_NO_ERROR, errMsg);
                    throw new DataMigrateException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE, errMsg);
                }
                saveMigrateDetail(map, dataMigrateTask);
            }
            pathIn.close();
            isr.close();
            reader.close();
        } catch (DataMigrateException e) {
            log.error("getOSSFileColumns error", e);
            throw e;
        }catch (Exception e) {
            log.error("getOSSFileColumns error", e);
        }
    }

    /**
     * 从oss下载文件
     *
     * @param bucketName
     * @param address
     * @return
     */
    private InputStream getInputStream(String bucketName, String address, DataMigrateConfig dataMigrateConfig) {
        try {
            AliyunVaultContext.setAccount(dataMigrateConfig.getBigdataAccount());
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
    private void dealDataMigrateFailed(DataMigrateTaskDO dataMigrateTask, Exception e) {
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
