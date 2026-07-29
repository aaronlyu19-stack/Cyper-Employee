package cn.caijiajia.channelcoreapi.common.datamigrate;

import cn.caijiajia.channelcoreapi.common.datamigrate.bo.ClsDataMigrateExternalData;
import cn.caijiajia.channelcoreapi.common.datamigrate.bo.DataMigrateContext;
import cn.caijiajia.channelcoreapi.common.datamigrate.enums.DataMigrateTaskStatus;
import cn.caijiajia.channelcoreapi.repository.po.DataMigrateTask;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * <pre>
 * 同步其他数据源到mysql数据库抽象服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/5
 */
public abstract class BaseDataMigrateService {

    private Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;

    /**
     * 同步数据到loancore
     *
     * @param clsDataMigrateExternalData cls数据迁移任务
     */
    public void syncDataToDb(ClsDataMigrateExternalData clsDataMigrateExternalData) {
        String databaseName = clsDataMigrateExternalData.getDatabaseName();
        String tableName = clsDataMigrateExternalData.getTableName();
        // 幂等校验
        List<DataMigrateTask> dataMigrateTasks = dataMigrateTaskService.queryDataMigrateTask(this.getDataSource(), databaseName, tableName, DataMigrateTaskStatus.PROCESSING);
        if (CollectionUtils.isNotEmpty(dataMigrateTasks)) {
            log.warn("ds {}, db {}, tb {} 数据迁移任务处理中,请稍后再试", this.getDataSource(), databaseName, tableName);
            return;
        }
        // 生成同步任务
        DataMigrateContext context = this.exeSyncTask(clsDataMigrateExternalData);
        // 保存同步数据明细
        this.saveSyncDetail(context, clsDataMigrateExternalData);
    }

    /**
     * 数据源
     *
     * @return
     */
    protected abstract String getDataSource();

    /**
     * 生成同步任务
     *
     * @param clsDataMigrateExternalData
     * @return
     */
    protected abstract DataMigrateContext exeSyncTask(ClsDataMigrateExternalData clsDataMigrateExternalData);

    /**
     * 保存同步数据明细
     *
     * @param dataMigrateContext
     * @param clsDataMigrateExternalData
     */
    protected abstract void saveSyncDetail(DataMigrateContext dataMigrateContext, ClsDataMigrateExternalData clsDataMigrateExternalData);
}
