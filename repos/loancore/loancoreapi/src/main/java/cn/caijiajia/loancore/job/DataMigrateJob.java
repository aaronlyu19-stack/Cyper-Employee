package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.component.bo.common.OssConfigBO;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.datamigrate.bo.ClsDataMigrateExternalData;
import cn.caijiajia.loancore.loancorebatch.datamigrate.enums.DataMigrateDataSource;
import cn.caijiajia.loancore.loancorebatch.datamigrate.enums.DataMigrateTableField;
import cn.caijiajia.loancore.loancorebatch.datamigrate.migrate.DataMigrateService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.google.gson.Gson;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * <pre>
 * 账务中心数据迁移通用任务，同步其他数据源数据至mysql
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
    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        try {
            ClsDataMigrateExternalData clsDataMigrateExternalData = Optional.ofNullable(externalData)
                    .filter(StringUtils::isNotBlank)
                    .map(data -> new Gson().fromJson(data, ClsDataMigrateExternalData.class))
                    .orElse(new ClsDataMigrateExternalData());
                if(StringUtils.isEmpty(clsDataMigrateExternalData.getFields())){
                    OssConfigBO ossConfig = configs.getOssConfig();
                    ExceptionUtils.checkArgument(ossConfig != null && MapUtils.isNotEmpty(ossConfig.getFiledsMap())
                            && StringUtils.isNotEmpty(ossConfig.getFiledsMap().get(clsDataMigrateExternalData.getTaskType())),"字段配置为空");
                    clsDataMigrateExternalData.setFields(ossConfig.getFiledsMap().get(clsDataMigrateExternalData.getTaskType()));
                }
                Boolean check = checkClsDataMigrate(clsDataMigrateExternalData);
            if (check) {
                dataMigrateService.dataMigrate(clsDataMigrateExternalData);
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
