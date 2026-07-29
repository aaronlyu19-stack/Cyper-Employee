package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.ILoanTagDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTagDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.mapper.LoanTagMapper;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * cls_loan_tag数据处理
 *
 * @author: wuqingwu
 * @create: 2025/07/19 10:38
 */
@Component
@Slf4j
public class ClsLoanTagDataMigrate implements IDataHandleService {

    @Autowired
    private DaoFactory daoFactory;

    @Override
    @DistLock(lockKeyPreFix = "migrate:loanTag:", lockKey = "#migrateDetail.uid")
    public void handle(DataMigrateDetailDO migrateDetail) {
        log.info("loanTagMigrate:" + JSONObject.toJSONString(migrateDetail));
        String uid = migrateDetail.getUid();
        LoanTagDO migrateLoanTag = transferObj(migrateDetail.getDynamicFields(), LoanTagDO.class);
        LoanTagDO loanTag = daoFactory.getDao(ILoanTagDao.class).findLoanTag(uid,migrateLoanTag.getBillNo());
        if (loanTag == null) {
            daoFactory.getDao(ILoanTagDao.class).save(migrateLoanTag);
        } else {
            // 若已存在，更新客户号，授信时间等字段
            LoanTagMapper.INSTANCE.mergeLoanTagDO(migrateLoanTag, loanTag);
            daoFactory.getDao(ILoanTagDao.class).save(loanTag);
        }
    }
}
