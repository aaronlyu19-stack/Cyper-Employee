package cn.caijiajia.channelcore.components.common.datamigrate;


import cn.caijiajia.channelcore.components.common.datamigrate.enums.DataMigrateDetailStatus;
import cn.caijiajia.channelcore.components.common.datamigrate.enums.DataMigrateTaskStatus;
import cn.caijiajia.channelcore.components.common.datamigrate.enums.TaskType;
import cn.caijiajia.channelcore.repository.entity.DataMigrateDetail;
import cn.caijiajia.channelcore.repository.entity.DataMigrateTask;
import cn.caijiajia.channelcore.repository.settlerule.DataMigrateDetailRepo;
import cn.caijiajia.channelcore.repository.settlerule.DataMigrateTaskRepo;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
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
    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;

    @Autowired
    private DataMigrateTaskRepo dataMigrateTaskRepo;
    @Autowired
    private DataMigrateDetailRepo dataMigrateDetailRepo;

    /**
     * 保存同步数据任务
     *
     * @param dataMigrateTask dataMigrateTask
     * @return boolean
     */
    public boolean saveSyncDataTask(DataMigrateTask dataMigrateTask) {
        return dataMigrateTaskRepo.save(dataMigrateTask) > 0;
    }


    /**
     * 更新同步数据任务
     *
     * @param dataMigrateTask dataMigrateTask
     * @return boolean
     */
    public boolean updateSyncDataTask(DataMigrateTask dataMigrateTask) {
        return dataMigrateTaskRepo.updateByPrimaryKey(dataMigrateTask) > 0;
    }

    /**
     * 保存同步数据任务明细
     *
     * @param dataMigrateDetail dataMigrateDetail
     * @return boolean
     */
    public boolean saveSyncDataDetail(DataMigrateDetail dataMigrateDetail) {
        return dataMigrateDetailRepo.save(dataMigrateDetail) > 0;
    }


    /**
     * 保存同步数据任务明细
     *
     * @param dataMigrateDetail dataMigrateDetail
     * @return boolean
     */
    public boolean updateSyncDataDetail(DataMigrateDetail dataMigrateDetail) {
        return dataMigrateDetailRepo.updateByPrimaryKey(dataMigrateDetail) > 0;
    }

    /**
     * 按状态查询的同步数据任务
     *
     * @param dataSource 数据源
     * @param dbName     数据库名
     * @param tableName  数据表名
     * @param taskStatus 任务状态
     * @return List
     */
    public List<DataMigrateTask> queryDataMigrateTask(String dataSource, String dbName, String tableName, DataMigrateTaskStatus taskStatus) {
        return dataMigrateTaskRepo.queryDataMigrateTask(dataSource, dbName, tableName, taskStatus.name());
    }

    /**
     * 按批次和状态查询同步任务明细
     *
     * @param batchNo      批次号
     * @param detailStatus 任务明细状态
     * @return List<DataMigrateDetail>
     */
    public List<DataMigrateDetail> queryDataMigrateDetail(String batchNo, DataMigrateDetailStatus detailStatus) {
        return dataMigrateDetailRepo.queryDataMigrateDetail(batchNo, detailStatus.name());
    }

    /**
     * 按状态查询的同步数据任务
     *
     * @param taskStatus 任务状态
     * @param taskType   任务类型
     * @return List<DataMigrateTask>
     */
    public List<DataMigrateTask> queryDataMigrateTask(DataMigrateTaskStatus taskStatus, TaskType taskType) {
        DataMigrateTask dataMigrateTask = dataMigrateTaskRepo.queryDataMigrateTask(taskStatus.name(), taskType.name());
        if (dataMigrateTask == null) {
            return Lists.newArrayList();
        }
        return Lists.newArrayList(dataMigrateTask);
    }

    /**
     * 按批次和状态查询同步任务明细
     * 分区分页查询
     *
     * @param taskIds       批次号
     * @param detailStatus  任务明细状态
     * @param limit         分页数
     * @param shardingTotal 总分区
     * @param shardingItem  当前分区
     * @return dataMigrateDetail
     */
    public List<DataMigrateDetail> queryDataMigrateDetail(List<Long> taskIds, DataMigrateDetailStatus detailStatus, Integer limit, Integer shardingTotal, Integer shardingItem) {
        return dataMigrateDetailRepo.queryDataMigrateDetail(taskIds, detailStatus.name(), limit, shardingTotal, shardingItem);
    }

}
