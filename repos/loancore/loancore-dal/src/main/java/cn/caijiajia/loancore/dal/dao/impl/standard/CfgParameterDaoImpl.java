package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ICfgParameterDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgParameterDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgParameterEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.CfgParameterRepository;
import cn.caijiajia.loancore.dal.dao.mapper.CfgParameterMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @author zfl
 * @date 2025/6/3 16:45
 */
@Component
public class CfgParameterDaoImpl implements ICfgParameterDao {

    @Autowired
    private CfgParameterRepository cfgParameterRepository;
    @Override
    public void save(CfgParameterDO cfgParameterDO) {
        CfgParameterEntity cfgParameterEntity = CfgParameterMapper.INSTANCE.convertCfgParameter(cfgParameterDO);
        cfgParameterRepository.save(cfgParameterEntity);
    }

    @Override
    public Optional<CfgParameterDO> findByParameterNo(String parameterNo) {
        Optional<CfgParameterEntity> cfgParameterEntity = cfgParameterRepository.findByParameterNo(parameterNo);
        return cfgParameterEntity.map(CfgParameterMapper.INSTANCE::convertCfgParameterDomain);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
