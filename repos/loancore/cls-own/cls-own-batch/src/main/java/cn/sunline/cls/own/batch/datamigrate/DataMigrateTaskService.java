package cn.sunline.cls.own.batch.datamigrate;

import cn.sunline.cls.base.facility.util.DateUtils;
import cn.sunline.cls.infrastructure.server.repos.RDataMigrateDetail;
import cn.sunline.cls.infrastructure.server.repos.RDataMigrateTask;
import cn.sunline.cls.infrastructure.shared.model.DataMigrateDetail;
import cn.sunline.cls.infrastructure.shared.model.DataMigrateTask;
import cn.sunline.cls.infrastructure.shared.model.QDataMigrateDetail;
import cn.sunline.cls.infrastructure.shared.model.QDataMigrateTask;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateDetailStatus;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateTaskStatus;
import cn.sunline.cls.own.batch.datamigrate.enums.TaskType;
import com.google.common.collect.Lists;
import com.querydsl.jpa.impl.JPAQueryFactory;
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

    private QDataMigrateTask qDataMigrateTask = QDataMigrateTask.dataMigrateTask;
    private QDataMigrateDetail qDataMigrateDetail = QDataMigrateDetail.dataMigrateDetail;

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private RDataMigrateTask rDataMigrateTask;
    @Autowired
    private RDataMigrateDetail rDataMigrateDetail;

    /**
     * 保存同步数据任务
     *
     * @param dataMigrateTask  dataMigrateTask
     * @return boolean
     */
    public boolean saveSyncDataTask(DataMigrateTask dataMigrateTask) {
        DataMigrateTask dataTask = rDataMigrateTask.save(dataMigrateTask);
        return dataTask.getId() != null;
    }

    /**
     * 保存同步数据任务明细
     *
     * @param dataMigrateDetail dataMigrateDetail
     * @return boolean
     */
    public boolean saveSyncDataDetail(DataMigrateDetail dataMigrateDetail) {
        DataMigrateDetail dataDetail = rDataMigrateDetail.save(dataMigrateDetail);
        return dataDetail.getId() != null;
    }

    /**
     * 按状态查询的同步数据任务
     *
     * @param dataSource 数据源
     * @param dbName     数据库名
     * @param tableName  数据表名
     * @return List
     */
    public List<DataMigrateTask> queryDataMigrateTask(String dataSource, String dbName, String tableName, DataMigrateTaskStatus taskStatus) {
        return new JPAQueryFactory(clsEm)
                .select(qDataMigrateTask).from(qDataMigrateTask)
                .where(qDataMigrateTask.dataSource.eq(dataSource), qDataMigrateTask.dbName.eq(dbName),
                        qDataMigrateTask.tableName.eq(tableName), qDataMigrateTask.handleStatus.eq(taskStatus.name()))
                .fetch();
    }

    /**
     * 按批次和状态查询同步任务明细
     *
     * @param batchNo      批次号
     * @param detailStatus 任务明细状态
     * @return  List<DataMigrateDetail>
     */
    public List<DataMigrateDetail> queryDataMigrateDetail(String batchNo, DataMigrateDetailStatus detailStatus) {
        return new JPAQueryFactory(clsEm)
                .select(qDataMigrateDetail).from(qDataMigrateDetail)
                .where(qDataMigrateDetail.batchNo.eq(batchNo), qDataMigrateDetail.handleStatus.eq(detailStatus.name()))
                .fetch();
    }

    /**
     * 按状态查询的同步数据任务
     *
     * @param taskStatus 任务状态
     * @return List<DataMigrateTask>
     */
    public List<DataMigrateTask> queryDataMigrateTask(DataMigrateTaskStatus taskStatus, TaskType taskType) {
        DataMigrateTask dataMigrateTask = new JPAQueryFactory(clsEm)
                .select(qDataMigrateTask).from(qDataMigrateTask)
                .where(qDataMigrateTask.handleStatus.eq(taskStatus.name()), qDataMigrateTask.taskType.eq(taskType.name()))
                .orderBy(qDataMigrateTask.updatedAt.desc())
                .limit(1)
                .fetchOne();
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
        return new JPAQueryFactory(clsEm)
                .select(qDataMigrateDetail).from(qDataMigrateDetail)
                .where(qDataMigrateDetail.taskId.in(taskIds),
                        qDataMigrateDetail.handleStatus.eq(detailStatus.name()),
                        qDataMigrateDetail.id.mod(shardingTotal.longValue()).eq(shardingItem.longValue()))
                .limit(limit)
                .fetch();
    }

}
