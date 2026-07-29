package cn.caijiajia.loancore.repository.operation;

import cn.caijiajia.loancore.dal.dao.ICfgChangeRecordDao;
import cn.caijiajia.loancore.dal.dao.ICfgLoanDao;
import cn.caijiajia.loancore.dal.dao.ICfgLoanLogDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgChangeRecordDO;
import cn.caijiajia.loancore.dal.dao.domain.CfgLoanDO;
import cn.caijiajia.loancore.dal.dao.domain.CfgLoanLogDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CfgLoanOperationRepoProxy {
    @Autowired
    private DaoFactory daoFactory;

    @Transactional(rollbackFor = Exception.class)
    public CfgChangeRecordDO save(CfgChangeRecordDO changeRecord,
                                  CfgLoanDO cfgLoan) {
        // 保存账务配置
        final ICfgLoanDao cfgLoanDao = daoFactory.getDao(ICfgLoanDao.class);
        cfgLoanDao.save(cfgLoan);
        // 保存账务配置日志
        final CfgLoanLogDO cfgLoanLog = CfgOperationRepositoryMapper.INSTANCE.convertCfgAccountingLog(cfgLoan);
        cfgLoanLog.setId(null);
        final ICfgLoanLogDao cfgLoanLogDao = daoFactory.getDao(ICfgLoanLogDao.class);
        cfgLoanLogDao.save(cfgLoanLog);
        // 保存配置变更记录
        final ICfgChangeRecordDao cfgChangeRecordDao = daoFactory.getDao(ICfgChangeRecordDao.class);
        cfgChangeRecordDao.save(changeRecord);
        return changeRecord;
    }

}
