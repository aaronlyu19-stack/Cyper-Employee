package cn.caijiajia.loancore.dal.dao.impl.standard;

import cn.caijiajia.loancore.dal.dao.ICfgParameterLogDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgParameterLogDO;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.CfgParameterLogEntity;
import cn.caijiajia.loancore.dal.dao.impl.standard.repository.CfgParameterLogRepository;
import cn.caijiajia.loancore.dal.dao.mapper.CfgParameterMapper;
import cn.caijiajia.loancore.function.enums.RepositoryMode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 参数日志
 * @author zfl
 * @date 2025/6/3 16:55
 */
@Component
public class CfgParameterLogImpl implements ICfgParameterLogDao {

    @Autowired
    private CfgParameterLogRepository cfgParameterLogRepository;
    @Override
    public void save(CfgParameterLogDO cfgParameterLogDO) {
        CfgParameterLogEntity cfgParameterLogEntity = CfgParameterMapper.INSTANCE.convertCfgParameterLog(cfgParameterLogDO);
        cfgParameterLogRepository.save(cfgParameterLogEntity);
    }

    @Override
    public RepositoryMode repositoryMode() {
        return RepositoryMode.STANDARD;
    }
}
