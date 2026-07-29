package cn.caijiajia.loancore.repository.operation;

import cn.caijiajia.loancore.dal.dao.ICfgChangeRecordDao;
import cn.caijiajia.loancore.dal.dao.ICfgProductDao;
import cn.caijiajia.loancore.dal.dao.ICfgProductLogDao;
import cn.caijiajia.loancore.dal.dao.domain.CfgChangeRecordDO;
import cn.caijiajia.loancore.dal.dao.domain.CfgProductDO;
import cn.caijiajia.loancore.dal.dao.domain.CfgProductLogDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CfgProductOperationRepoProxy {
    @Autowired
    private DaoFactory daoFactory;

    @Transactional(rollbackFor = Exception.class)
    public CfgChangeRecordDO save(CfgChangeRecordDO changeRecord,
                                  CfgProductDO product) {
        // 保存产品配置
        final ICfgProductDao productDao = daoFactory.getDao(ICfgProductDao.class);
        productDao.save(product);
        // 保存产品配置日志
        CfgProductLogDO cfgProductLog = CfgOperationRepositoryMapper.INSTANCE.convertCfgProductLog(product);
        cfgProductLog.setId(null);
        final ICfgProductLogDao cfgProductLogDao = daoFactory.getDao(ICfgProductLogDao.class);
        cfgProductLogDao.save(cfgProductLog);
        // 保存配置变更记录
        final ICfgChangeRecordDao cfgChangeRecordDao = daoFactory.getDao(ICfgChangeRecordDao.class);
        cfgChangeRecordDao.save(changeRecord);
        return changeRecord;
    }


    private CfgChangeRecordDO saveResult(CfgChangeRecordDO changeRecord, CfgProductDO product) {
        // 保存产品配置
        final ICfgProductDao productDao = daoFactory.getDao(ICfgProductDao.class);
        productDao.save(product);
        // 保存配置变更记录
        final ICfgChangeRecordDao cfgChangeRecordDao = daoFactory.getDao(ICfgChangeRecordDao.class);
        cfgChangeRecordDao.save(changeRecord);
        return changeRecord;
    }


}
