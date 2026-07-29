package cn.caijiajia.channelcoreapi.api.job.migrate;


import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcoreapi.common.datamigrate.DataMigrateService;
import cn.caijiajia.channelcoreapi.common.datamigrate.bo.ClsDataMigrateExternalData;
import cn.caijiajia.channelcoreapi.common.datamigrate.enums.DataMigrateDataSource;
import cn.caijiajia.channelcoreapi.common.datamigrate.enums.DataMigrateTableField;
import cn.caijiajia.channelcoreapi.common.datamigrate.enums.TaskType;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Optional;

import static cn.caijiajia.channelcore.utils.DateUtil.SECOND_DATE_FORMAT;

/**
 * <pre>
 * 核心数据迁移任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/6
 */
@JobInfo(jobName = "dataMigrateJob")
public class DataMigrateJob extends JobExecutor {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private DataMigrateService dataMigrateService;

    @Override
    public JobResult execute(String externalData) {
        try {
            ClsDataMigrateExternalData clsDataMigrateExternalData = Optional.ofNullable(externalData)
                    .filter(StringUtils::isNotBlank)
                    .map(data -> new Gson().fromJson(data, ClsDataMigrateExternalData.class))
                    .orElse(new ClsDataMigrateExternalData());

            if (StringUtils.isBlank(clsDataMigrateExternalData.getPartition())) {
                String partition = getPartition();
                clsDataMigrateExternalData.setPartition(partition);
            }
            Boolean check = checkClsDataMigrate(clsDataMigrateExternalData);
            if (check) {
                String taskType = clsDataMigrateExternalData.getTaskType();
                if (StringUtils.isEmpty(taskType)) {
                    clsDataMigrateExternalData.setTaskType(TaskType.HB_DATA_MIGRATE.name());
                }
                dataMigrateService.dataMigrate(clsDataMigrateExternalData);
            }
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private static String getPartition() throws Exception {
        String today = DateFormatUtils.format(new Date(), SECOND_DATE_FORMAT);
        String yesterday = DateUtil.getDateAddN(today, -1);
        return String.format("ds=%s", yesterday);
    }

    /**
     * 校验job入参是否合法
     *
     * @param clsDataMigrateExternalData
     * @return
     */
    private Boolean checkClsDataMigrate(ClsDataMigrateExternalData clsDataMigrateExternalData) {
        String fields = clsDataMigrateExternalData.getFields();
        String dataSource = clsDataMigrateExternalData.getDataSource();
        if (StringUtils.isAnyBlank(fields, clsDataMigrateExternalData.getDatabaseName(), clsDataMigrateExternalData.getTableName()
                , dataSource)) {
            log.warn("param is empty,stop job");
            return false;
        }
        if (!fields.contains(DataMigrateTableField.UID.name().toLowerCase())
                || !fields.contains(DataMigrateTableField.BIZ_KEY.name().toLowerCase())) {
            log.warn("param field is error,stop job");
            return false;
        }
        DataMigrateDataSource migrateDataSource = DataMigrateDataSource.valueFrom(dataSource);
        if (migrateDataSource == null) {
            log.warn("param datasource is error,stop job");
            return false;
        }

        return true;
    }
}
