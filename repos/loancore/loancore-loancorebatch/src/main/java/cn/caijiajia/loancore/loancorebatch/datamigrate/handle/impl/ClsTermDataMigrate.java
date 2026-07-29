package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.mapper.TermMapper;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/12/5 6:33 PM
 */
@Component
@Slf4j
public class ClsTermDataMigrate implements IDataHandleService {

    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    @Override
    @DistLock(lockKeyPreFix = "migrate:term:", lockKey = "#migrateDetail.uid")
    public void handle(DataMigrateDetailDO migrateDetail) {
        log.info("termMigrate:" + JSONObject.toJSONString(migrateDetail));
        String uid = migrateDetail.getUid();
        TermDO migrateTerm = transferObj(migrateDetail.getDynamicFields(), TermDO.class);
        TermDO term = daoFactory.getDao(ITermDao.class).findTerm(uid,migrateTerm.getTermId());
        if (term == null) {
            daoFactory.getDao(ITermDao.class).save(migrateTerm);
        } else {
            // 若已存在，更新客户号，授信时间等字段
            TermMapper.INSTANCE.mergeTermDO(migrateTerm, term);
            daoFactory.getDao(ITermDao.class).save(term);
        }
        // 账户客户数据统计
        accountRepositoryProxy.statCustomerAndAccount(uid);
    }

}
