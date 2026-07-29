package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXLoanFundDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanFundPo;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/3/26 4:14 PM
 */
@Component
@Slf4j
public class ZHXFundLoanSync  implements IDataHandleService {

    @Autowired
    private ZHXLoanFundDaoImpl zhxLoanFundDao;

    @Override
    @DistLock(lockKeyPreFix = "migrate:zhx:loanFund:", lockKey = "#dataMigrateDetail.uid")
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("zhxLoanFundMigrate:" + JSONObject.toJSONString(dataMigrateDetail));
        String uid = dataMigrateDetail.getUid();
        ClsLoanFundPo migrateLoan = transferObj(dataMigrateDetail.getDynamicFields(),ClsLoanFundPo.class);
        ClsLoanFundPo loan = zhxLoanFundDao.findLoanFundPoByBillNo(uid, migrateLoan.getBillNo());
        if (loan == null) {
            zhxLoanFundDao.save(migrateLoan);
        } else {
            LoanConvert.INSTANCE.mergeLoanFundPO(migrateLoan, loan);
            zhxLoanFundDao.updateWithOptimisticLock(loan);
        }
    }
}
