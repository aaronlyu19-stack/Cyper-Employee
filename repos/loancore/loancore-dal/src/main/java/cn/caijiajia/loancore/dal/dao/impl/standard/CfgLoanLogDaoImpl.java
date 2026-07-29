package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ICfgLoanLogDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgLoanLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgLoanLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.CfgLoanLogRepository;
import cn.caijiajia.loancore.dal.dao.mapper.ConfigLoanMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * CfgLoanLogDaoImpl
 * @author zfl
 * @date 2025/6/3 17:10
 */
@Component
public class CfgLoanLogDaoImpl implements ICfgLoanLogDao {

    @Autowired
    private CfgLoanLogRepository cfgLoanLogRepository;

    @Override
    public void save(CfgLoanLogDO cfgLoanLogDO) {
        CfgLoanLogEntity cfgLoanLogEntity = ConfigLoanMapper.INSTANCE.convertCfgLoanLog(cfgLoanLogDO);
        cfgLoanLogRepository.save(cfgLoanLogEntity);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
