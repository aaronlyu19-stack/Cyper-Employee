package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.IDataMigrateTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateTaskDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.DataMigrateTaskEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.DataMigrateTaskRepository;
import cn.caijiajia.loancore.dal.dao.mapper.LoanMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/12/5 4:38 PM
 */
@Component
public class DataMigrateTaskDaoImpl implements IDataMigrateTaskDao {


    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private DataMigrateTaskRepository repository;

    public void save(DataMigrateTaskDO dataMigrateTask) {
        DataMigrateTaskEntity entity = LoanMapper.INSTANCE.convert(dataMigrateTask);
        if (entity.getId() != null) {
            repository.updateEntity(em, entity, DataMigrateTaskEntity.class);
        } else {
            DataMigrateTaskEntity result = repository.save(entity);
            dataMigrateTask.setId(result.getId());
        }
    }

    @Override
    public List<DataMigrateTaskDO> queryDataMigrateTask(String dataSource, String dbName, String tableName, String handleStatus) {
        List<DataMigrateTaskEntity> taskDOS = repository.queryDataMigrateTask(dataSource, dbName, tableName, handleStatus);
        return taskDOS.stream().map(LoanMapper.INSTANCE::convert).collect(Collectors.toList());
    }

    @Override
    public List<DataMigrateTaskDO> queryDataMigrateTask(String handleStatus, String taskType) {
        List<DataMigrateTaskEntity> taskDOS =  repository.queryDataMigrateTaskByTaskType(handleStatus,taskType);
        return taskDOS.stream().map(LoanMapper.INSTANCE::convert).collect(Collectors.toList());
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
