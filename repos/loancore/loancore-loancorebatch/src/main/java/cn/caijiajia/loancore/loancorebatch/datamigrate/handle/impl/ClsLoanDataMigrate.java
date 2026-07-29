package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.ILoanDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.mapper.LoanMapper;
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
public class ClsLoanDataMigrate implements IDataHandleService {

    @Autowired
    private DaoFactory daoFactory;


    @Override
    @DistLock(lockKeyPreFix = "migrate:loan:", lockKey = "#migrateDetail.uid")
    public void handle(DataMigrateDetailDO migrateDetail) {
        log.info("loanMigrate:" + JSONObject.toJSONString(migrateDetail));
        String uid = migrateDetail.getUid();
        LoanDO migrateLoan = transferObj(migrateDetail.getDynamicFields(),LoanDO.class);
        LoanDO loan = daoFactory.getDao(ILoanDao.class).findLoan(uid, migrateLoan.getBillNo());
        if (loan == null) {
            daoFactory.getDao(ILoanDao.class).save(migrateLoan);
        } else {
            // 若已存在，更新客户号，授信时间等字段
            LoanMapper.INSTANCE.mergeLoanDO(migrateLoan, loan);
            daoFactory.getDao(ILoanDao.class).save(loan);
        }
    }

}
