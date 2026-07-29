package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.IDataMigrateDetailDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.DataMigrateDetailEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.DataMigrateDetailRepository;
import cn.caijiajia.loancore.dal.dao.mapper.LoanMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
public class DataMigrateDetailDaoImpl implements IDataMigrateDetailDao {


    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private DataMigrateDetailRepository repository;

    public void save(DataMigrateDetailDO dataMigrateDetailDO) {
        DataMigrateDetailEntity entity = LoanMapper.INSTANCE.convert(dataMigrateDetailDO);
        if (entity.getId() != null) {
            repository.updateEntity(em, entity, DataMigrateDetailEntity.class);
        } else {
            DataMigrateDetailEntity result = repository.save(entity);
            dataMigrateDetailDO.setId(result.getId());
        }
    }
    public List<DataMigrateDetailDO> queryDataMigrateDetail(List<Long> taskIds, String detailStatus, Integer shardingTotal, Integer shardingItem, Integer limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<DataMigrateDetailEntity> entityList = repository.queryDataMigrateDetailPage(taskIds, detailStatus, shardingTotal, shardingItem, pageable);
        return entityList.stream().map(LoanMapper.INSTANCE::convert).collect(Collectors.toList());
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
