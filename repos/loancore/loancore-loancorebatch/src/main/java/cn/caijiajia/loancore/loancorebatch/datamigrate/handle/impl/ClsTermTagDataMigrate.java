package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.ITermTagDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.TermTagDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.mapper.TermTagMapper;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * term_tag数据处理
 *
 * @author: wuqingwu
 * @create: 2025/07/19 10:22
 */
@Component
@Slf4j
public class ClsTermTagDataMigrate implements IDataHandleService {

    @Autowired
    private DaoFactory daoFactory;

    @Override
    @DistLock(lockKeyPreFix = "migrate:termTag:", lockKey = "#migrateDetail.uid")
    public void handle(DataMigrateDetailDO migrateDetail) {
        log.info("termTagMigrate:" + JSONObject.toJSONString(migrateDetail));
        String uid = migrateDetail.getUid();
        TermTagDO migrateTermTag = transferObj(migrateDetail.getDynamicFields(), TermTagDO.class);
        TermTagDO termTag = daoFactory.getDao(ITermTagDao.class).findTermTag(uid,migrateTermTag.getTermId());
        if (termTag == null) {
            daoFactory.getDao(ITermTagDao.class).save(migrateTermTag);
        } else {
            // 若已存在，更新客户号，授信时间等字段
            TermTagMapper.INSTANCE.mergeTermTagDO(migrateTermTag, termTag);
            daoFactory.getDao(ITermTagDao.class).save(termTag);
        }
    }
}
