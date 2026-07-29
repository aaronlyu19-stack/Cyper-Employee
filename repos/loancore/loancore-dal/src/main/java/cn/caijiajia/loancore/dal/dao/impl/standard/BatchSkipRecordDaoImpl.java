package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.IBatchSkipRecordDao;
import cn.caijiajia.loancore.dal.dao.domain.BatchSkipRecordDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.BatchSkipRecordEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.BatchSkipRecordRepository;
import cn.caijiajia.loancore.dal.dao.mapper.BatchSkipRecordMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 跑批丢弃记录相关数据访问实现
 *
 * @author zfl
 * @date 2024/10/30 18:04
 */
@Component
public class BatchSkipRecordDaoImpl implements IBatchSkipRecordDao {

    @Autowired
    private BatchSkipRecordRepository batchSkipRecordRepository;
    @PersistenceContext(unitName = "default")
    private EntityManager em;

    public void saveAll(List<BatchSkipRecordDO> batchSkipRecordDOS) {
        if (CollectionUtils.isEmpty(batchSkipRecordDOS)) {
            return;
        }
        List<BatchSkipRecordEntity> batchSkipRecordEntities = BatchSkipRecordMapper.INSTANCE.convertBatchSkipRecordEntityList(batchSkipRecordDOS);
        // 更新
//        batchSkipRecordEntities.stream()
//                .filter(entity -> entity.getId() != null)
//                .forEach(entity -> batchSkipRecordRepository.(em, entity, BatchSkipRecordEntity.class));

        // 新增
        final List<BatchSkipRecordEntity> insertEntryList = batchSkipRecordEntities.stream()
                .filter(entity -> entity.getId() == null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(insertEntryList)) {
            batchSkipRecordRepository.saveAll(insertEntryList);
        }
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }


}
