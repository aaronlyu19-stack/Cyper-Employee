package cn.caijiajia.loancore.repository.operation;

import cn.caijiajia.loancore.dal.dao.ICfgChangeRecordDao;
import cn.caijiajia.loancore.dal.dao.ICfgParameterDao;
import cn.caijiajia.loancore.dal.dao.ICfgParameterLogDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgChangeRecordDO;
import cn.caijiajia.loancore.dal.dao.domain.CfgParameterDO;
import cn.caijiajia.loancore.dal.dao.domain.CfgParameterLogDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 参数片配置存储层
 *
 * @author wangtaotao
 */
@Component
public class CfgParameterOperationRepoProxy {

    @Autowired
    private DaoFactory daoFactory;

    @Transactional(rollbackFor = Exception.class)
    public CfgChangeRecordDO save(CfgChangeRecordDO changeRecord,
                     CfgParameterDO parameter) {
        // 保存参数片
        final ICfgParameterDao cfgParameterDao = daoFactory.getDao(ICfgParameterDao.class);
        cfgParameterDao.save(parameter);
        // 保存参数片配置日志
        CfgParameterLogDO cfgParameterLog = CfgOperationRepositoryMapper.INSTANCE.convertParameterLog(parameter);
        cfgParameterLog.setId(null);
        final ICfgParameterLogDao cfgParameterLogDao = daoFactory.getDao(ICfgParameterLogDao.class);
        cfgParameterLogDao.save(cfgParameterLog);
        // 保存配置变更记录
        final ICfgChangeRecordDao cfgChangeRecordDao = daoFactory.getDao(ICfgChangeRecordDao.class);
        cfgChangeRecordDao.save(changeRecord);
        return changeRecord;
    }
}
