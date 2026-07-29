package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ICfgProductDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgProductDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgProductEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.CfgProductRepository;
import cn.caijiajia.loancore.dal.dao.mapper.CfgProductMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Optional;

/**
 * @author zfl
 * @date 2025/6/3 16:26
 */
@Component
public class CfgProductDaoImpl implements ICfgProductDao {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Autowired
    private CfgProductRepository cfgProductRepository;

    @Override
    public void save(CfgProductDO cfgProductDO) {
        final CfgProductEntity cfgChangeRecordEntity = CfgProductMapper.INSTANCE.convertCfgProduct(cfgProductDO);
        cfgProductRepository.save(cfgChangeRecordEntity);
    }

    @Override
    public Optional<CfgProductDO> findByProductCode(String productCode) {
        final Optional<CfgProductEntity> productEntity = cfgProductRepository.findByProductCode(productCode);
        return productEntity.map(CfgProductMapper.INSTANCE::convertCfgProductDomain);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
