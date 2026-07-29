package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ICfgLoanDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgLoanDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgLoanEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.CfgLoanRepository;
import cn.caijiajia.loancore.dal.dao.mapper.ConfigLoanMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Optional;

/**
 * @author zfl
 * @date 2025/6/3 17:01
 */
@Component
public class CfgLoanDaoImpl implements ICfgLoanDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private CfgLoanRepository cfgLoanRepository;
    @Override
    public void save(CfgLoanDO cfgLoanDO) {
        CfgLoanEntity cfgLoanEntity = ConfigLoanMapper.INSTANCE.convertCfgLoan(cfgLoanDO);
        cfgLoanRepository.save(cfgLoanEntity);
    }

    @Override
    public Optional<CfgLoanDO> findByProductCodeAndAssetIdAndChannel(String productCode, String assetId, String channel) {
        final Optional<CfgLoanEntity> cfgLoanEntity = cfgLoanRepository.findByProductCodeAndAssetIdAndChannel(productCode, assetId, channel);
        return cfgLoanEntity.map(ConfigLoanMapper.INSTANCE::convertCfgLoanDomain);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
