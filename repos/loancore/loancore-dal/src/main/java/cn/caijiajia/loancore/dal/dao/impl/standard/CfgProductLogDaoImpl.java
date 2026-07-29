package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ICfgProductLogDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgProductLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgProductLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.CfgProductLogRepository;
import cn.caijiajia.loancore.dal.dao.mapper.CfgProductMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author zfl
 * @date 2025/6/3 16:40
 */
@Component
public class CfgProductLogDaoImpl implements ICfgProductLogDao {
    @Autowired
    private CfgProductLogRepository cfgProductLogRepository;
    @Override
    public void save(CfgProductLogDO cfgProductLogDO) {
        CfgProductLogEntity cfgProductLogEntity = CfgProductMapper.INSTANCE.convertCfgProductLog(cfgProductLogDO);
        cfgProductLogRepository.save(cfgProductLogEntity);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
