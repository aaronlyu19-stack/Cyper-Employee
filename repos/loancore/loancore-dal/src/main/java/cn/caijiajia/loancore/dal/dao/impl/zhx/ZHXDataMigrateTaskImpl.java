package cn.caijiajia.loancore.dal.dao.impl.zhx;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.loancore.dal.dao.IDataMigrateTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateTaskDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.DataMigrateConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.CommonBaseMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.mapper.ZHXDataMigrateTaskMapper;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.DataMigrateTaskPo;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author zfl
 * @date 2025/3/19 21:06
 */
@Component
public class ZHXDataMigrateTaskImpl extends CommonBaseMapper<ZHXDataMigrateTaskMapper, DataMigrateTaskPo> implements IDataMigrateTaskDao {

    @Autowired
    private ZHXDataMigrateTaskMapper zhxDataMigrateTaskMapper;

    @Override
    public void save(DataMigrateTaskDO dataMigrateTask) {
        if (Objects.isNull(dataMigrateTask)) {
            return;
        }
        DataMigrateTaskPo dataMigrateTaskPo = DataMigrateConvert.INSTANCE.convertDataMigrateTaskPo(dataMigrateTask);
        if (dataMigrateTaskPo.getId() == null) {
            insert(dataMigrateTaskPo);
            dataMigrateTask.setId(dataMigrateTaskPo.getId());
        } else {
            updateWithOptimisticLock(dataMigrateTaskPo);
        }
    }

    @Override
    public List<DataMigrateTaskDO> queryDataMigrateTask(String dataSource, String dbName, String tableName, String handleStatus) {
        Condition<DataMigrateTaskPo> condition = new Condition<>(DataMigrateTaskPo.class);
        condition.and().andEqual(DataMigrateTaskPo::getDataSource, dataSource)
                .andEqual(DataMigrateTaskPo::getDbName, dbName)
                .andEqual(DataMigrateTaskPo::getTableName, tableName)
                .andEqual(DataMigrateTaskPo::getHandleStatus, handleStatus);
        List<DataMigrateTaskPo> dataMigrateTaskPos = zhxDataMigrateTaskMapper.findAllByCondition(condition);
        return DataMigrateConvert.INSTANCE.convertDataMigrateTaskDO(dataMigrateTaskPos);
    }

    @Override
    public List<DataMigrateTaskDO> queryDataMigrateTask(String handleStatus, String taskType) {
        Condition<DataMigrateTaskPo> condition = new Condition<>(DataMigrateTaskPo.class);
        condition.and().andEqual(DataMigrateTaskPo::getTaskType, taskType)
                .andEqual(DataMigrateTaskPo::getHandleStatus, handleStatus);
        List<DataMigrateTaskPo> dataMigrateTaskPos = zhxDataMigrateTaskMapper.findAllByCondition(condition);
        return DataMigrateConvert.INSTANCE.convertDataMigrateTaskDO(dataMigrateTaskPos);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.ZHX;
    }
}
