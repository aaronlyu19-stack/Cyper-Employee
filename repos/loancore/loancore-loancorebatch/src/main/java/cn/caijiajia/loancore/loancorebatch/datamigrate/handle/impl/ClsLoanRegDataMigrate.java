package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.ILoanRegDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanRegDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.mapper.LoanRegMapper;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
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
public class ClsLoanRegDataMigrate implements IDataHandleService {

    @Autowired
    private DaoFactory daoFactory;

    @Override
    @DistLock(lockKeyPreFix = "migrate:loanReg:", lockKey = "#migrateDetail.uid")
    public void handle(DataMigrateDetailDO migrateDetail) {
        log.info("loanRegMigrate:" + JSONObject.toJSONString(migrateDetail));
        String uid = migrateDetail.getUid();
        LoanRegDO migrateLoanReg = transferObj(migrateDetail.getDynamicFields(),LoanRegDO.class);
        final ILoanRegDao loanRegDao = daoFactory.getDao(ILoanRegDao.class);
        LoanRegDO loanReg = loanRegDao.findAddByBillNo(uid, migrateLoanReg.getBillNo());
        if (loanReg == null) {
            loanRegDao.save(migrateLoanReg);
        } else {
            // 若已存在，更新客户号，授信时间等字段
            LoanRegMapper.INSTANCE.mergeLoanRegDO(migrateLoanReg, loanReg);
            loanRegDao.save(loanReg);
        }
    }

}
