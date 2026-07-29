package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ILoanLogSyncTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanLogSyncTaskEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.LoanLogSyncTaskRepository;
import cn.caijiajia.loancore.dal.dao.mapper.LoanLogSyncTaskMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 借据日志同步任务数据访问实现
 * </pre>
 * Created by Claude Code on 2025/12/16.
 */
@Component
public class LoanLogSyncTaskDaoImpl implements ILoanLogSyncTaskDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    @Autowired
    private LoanLogSyncTaskRepository loanLogSyncTaskRepository;

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }

    @Override
    public void save(LoanLogSyncTaskDO loanLogSyncTask) {
        // 自动计算分片键
        if (loanLogSyncTask.getShardingKey() == null) {
            int shardingKey = calculateShardKey(
                    loanLogSyncTask.getUid(),
                    loanLogSyncTask.getShardTotal()
            );
            loanLogSyncTask.setShardingKey(shardingKey);
        }

        final LoanLogSyncTaskEntity entity = LoanLogSyncTaskMapper.INSTANCE.convertToEntity(loanLogSyncTask);
        if (entity.getId() != null) {
            loanLogSyncTaskRepository.updateEntity(em, entity, LoanLogSyncTaskEntity.class);
        } else {
            loanLogSyncTaskRepository.save(entity);
        }
    }

    @Override
    public void saveAll(List<LoanLogSyncTaskDO> loanLogSyncTaskList) {
        // 批量设置分片键
        loanLogSyncTaskList.forEach(task -> {
            if (task.getShardingKey() == null) {
                int shardKey = calculateShardKey(task.getUid(), task.getShardTotal());
                task.setShardingKey(shardKey);
            }
        });

        final List<LoanLogSyncTaskEntity> entityList = LoanLogSyncTaskMapper.INSTANCE.convertToEntity(loanLogSyncTaskList);
        // 更新
        entityList.stream()
                .filter(entity -> entity.getId() != null)
                .forEach(entity -> loanLogSyncTaskRepository.updateEntity(em, entity, LoanLogSyncTaskEntity.class));
        // 新增
        final List<LoanLogSyncTaskEntity> saveEntityList = entityList.stream()
                .filter(entity -> entity.getId() == null)
                .collect(Collectors.toList());
        loanLogSyncTaskRepository.saveAll(saveEntityList);
    }

    @Override
    public List<LoanLogSyncTaskDO> findByShardKeyAndStatusWithLimit(int shardingKey,
                                                                    List<String> handleStatusList,
                                                                    int limit) {
        final List<LoanLogSyncTaskEntity> entityList = loanLogSyncTaskRepository.findByShardKeyAndStatusWithLimit(shardingKey, handleStatusList, limit);
        return LoanLogSyncTaskMapper.INSTANCE.convertToDomain(entityList);
    }

    @Override
    public List<LoanLogSyncTaskDO> findAllByUidAndBillNo(String uid, String billNo, List<String> handleStatusList) {
        final List<LoanLogSyncTaskEntity> entityList = loanLogSyncTaskRepository.findAllByUidAndBillNo(uid, billNo, handleStatusList);
        return LoanLogSyncTaskMapper.INSTANCE.convertToDomain(entityList);
    }

    @Override
    public List<LoanLogSyncTaskDO> findByAdjustIdAndBillNo(String adjustId, String billNo) {
        final List<LoanLogSyncTaskEntity> entityList = loanLogSyncTaskRepository.findByAdjustIdAndBillNo(adjustId, billNo);
        return LoanLogSyncTaskMapper.INSTANCE.convertToDomain(entityList);
    }


    /**
     * 计算分片键
     *
     * @param uid        用户ID
     * @param shardTotal 分片总数
     * @return 分片键
     */
    private int calculateShardKey(String uid, Integer shardTotal) {
        return Math.abs(uid.hashCode()) % shardTotal;
    }
}
