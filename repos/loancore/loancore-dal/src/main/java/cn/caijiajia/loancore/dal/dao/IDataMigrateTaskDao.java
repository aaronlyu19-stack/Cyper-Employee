package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.DataMigrateTaskDO;

import java.util.List;

/**
 * <pre>
 * 同步数据任务相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/5
 */
public interface IDataMigrateTaskDao extends IBaseDao {


    /**
     * 保存同步数据任务
     *
     * @param dataMigrateTask  dataMigrateTask
     */
    void save(DataMigrateTaskDO dataMigrateTask);

    List<DataMigrateTaskDO> queryDataMigrateTask(String dataSource, String dbName, String tableName, String handleStatus);
    /**
     * 按状态查询的同步数据任务
     *
     * @param taskStatus 任务状态
     * @return List<DataMigrateTaskEntity>
     */
    List<DataMigrateTaskDO> queryDataMigrateTask(String taskStatus, String taskType);
}
