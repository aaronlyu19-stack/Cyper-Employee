package cn.caijiajia.loancore.loancorebatch.datamigrate.migrate;

import cn.caijiajia.loancore.dal.dao.IDataMigrateDetailDao;
import cn.caijiajia.loancore.dal.dao.IDataMigrateTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateTaskDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.datamigrate.enums.DataMigrateDetailStatus;
import cn.caijiajia.loancore.loancorebatch.datamigrate.enums.DataMigrateTaskStatus;
import cn.caijiajia.loancore.loancorebatch.datamigrate.enums.TaskType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <pre>
 * 同步数据任务相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/5
 */
@Service
public class DataMigrateTaskService {

    @Autowired
    private DaoFactory daoFactory;

    /**
     * 保存同步数据任务
     *
     * @param dataMigrateTask dataMigrateTask
     * @return boolean
     */
    public void saveSyncDataTask(DataMigrateTaskDO dataMigrateTask) {
        daoFactory.getDao(IDataMigrateTaskDao.class).save(dataMigrateTask);
    }

    /**
     * 保存同步数据任务明细
     *
     * @param dataMigrateDetail dataMigrateDetail
     * @return boolean
     */
    public void saveSyncDataDetail(DataMigrateDetailDO dataMigrateDetail) {
        daoFactory.getDao(IDataMigrateDetailDao.class).save(dataMigrateDetail);
    }

    /**
     * 按状态查询的同步数据任务
     *
     * @param dataSource 数据源
     * @param dbName     数据库名
     * @param tableName  数据表名
     * @return List
     */
    public List<DataMigrateTaskDO> queryDataMigrateTask(String dataSource, String dbName, String tableName, DataMigrateTaskStatus taskStatus) {
        return daoFactory.getDao(IDataMigrateTaskDao.class).queryDataMigrateTask(dataSource, dbName, tableName, taskStatus.name());
    }

    /**
     * 按状态查询的同步数据任务
     *
     * @param taskStatus 任务状态
     * @return List<DataMigrateTaskEntity>
     */
    public List<DataMigrateTaskDO> queryDataMigrateTask(DataMigrateTaskStatus taskStatus, TaskType taskType) {
        return daoFactory.getDao(IDataMigrateTaskDao.class).queryDataMigrateTask(taskStatus.name(), taskType.name());
    }

    /**
     * 按批次和状态查询同步任务明细
     * 分区分页查询
     *
     * @param taskIds       批次号
     * @param detailStatus  任务明细状态
     * @param shardingTotal 总分区
     * @param shardingItem  当前分区
     * @param limit         分页数
     * @return dataMigrateDetail
     */
    public List<DataMigrateDetailDO> queryDataMigrateDetail(List<Long> taskIds, DataMigrateDetailStatus detailStatus, Integer shardingTotal, Integer shardingItem, Integer limit) {
        return daoFactory.getDao(IDataMigrateDetailDao.class).queryDataMigrateDetail(taskIds, detailStatus.name(), shardingTotal, shardingItem, limit);
    }

}
