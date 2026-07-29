package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ICfgChangeRecordDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgChangeRecordDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgChangeRecordEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.CfgChangeRecordRepository;
import cn.caijiajia.loancore.dal.dao.mapper.CfgChangeRecordMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Optional;

/**
 * 配置变更记录Dao实现类
 * @author zfl
 * @date 2025/6/3 16:06
 */
@Component
public class CfgChangeRecordDaoImpl implements ICfgChangeRecordDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private CfgChangeRecordRepository cfgChangeRecordRepository;

    @Override
    public void save(CfgChangeRecordDO cfgChangeRecordDO) {
        final CfgChangeRecordEntity cfgChangeRecordEntity = CfgChangeRecordMapper.INSTANCE.convertCfgChangeRecord(cfgChangeRecordDO);
        cfgChangeRecordRepository.save(cfgChangeRecordEntity);
    }

    @Override
    public Optional<CfgChangeRecordDO> findByChangeNo(String changeNo) {
        Optional<CfgChangeRecordEntity> recordEntity = cfgChangeRecordRepository.findByChangeNo(changeNo);
        return recordEntity.map(CfgChangeRecordMapper.INSTANCE::convertCfgChangeRecordDomain);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
