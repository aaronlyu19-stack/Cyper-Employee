package cn.sunline.batch.exectorJob;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.cls.own.batch.dataInit.DataInitService;
import cn.sunline.cls.own.batch.dataInit.bo.DataInitExternalData;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateDataSource;
import cn.sunline.cls.own.batch.datamigrate.enums.TaskType;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * @author zfl
 * @date 2023/5/30 20:17
 */
@JobInfo(jobName = "dataInitJob")
public class DataInitJob extends JobExecutor {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private DataInitService dataInitService;

    @Override
    public JobResult execute(String externalData) {
        try {
            log.info("dataInitJob start");
            DataInitExternalData initExternalData = Optional.ofNullable(externalData)
                    .filter(StringUtils::isNotBlank)
                    .map(data -> new Gson().fromJson(data, DataInitExternalData.class))
                    .orElse(new DataInitExternalData());

            Boolean check = checkClsDataMigrate(initExternalData);
            if (check) {
                String taskType = initExternalData.getTaskType();
                if (StringUtils.isEmpty(taskType)) {
                    initExternalData.setTaskType(TaskType.ARCH_HBASE.name());
                }
                dataInitService.run(initExternalData);
            }
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 校验job入参是否合法
     *
     * @param initExternalData
     * @return
     */
    private Boolean checkClsDataMigrate(DataInitExternalData initExternalData) {
        String fields = initExternalData.getFields();
        String dataSource = initExternalData.getDataSource();
        if (StringUtils.isAnyBlank(fields, initExternalData.getDatabaseName(), initExternalData.getTableName()
                , dataSource)) {
            log.warn("param is empty,stop job");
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
