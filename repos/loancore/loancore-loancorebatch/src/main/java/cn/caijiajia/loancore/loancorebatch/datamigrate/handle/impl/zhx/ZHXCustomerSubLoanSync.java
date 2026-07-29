package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXSubLoanDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubLoanPo;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/3/26 4:12 PM
 */
@Component
@Slf4j
public class ZHXCustomerSubLoanSync  implements IDataHandleService {

    @Autowired
    private ZHXSubLoanDaoImpl zhxSubLoanDao;

    @Override
    @DistLock(lockKeyPreFix = "migrate:zhx:subLoan:", lockKey = "#dataMigrateDetail.uid")
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("zhxSubLoanMigrate:" + JSONObject.toJSONString(dataMigrateDetail));
        String uid = dataMigrateDetail.getUid();
        ClsSubLoanPo migrateLoan = transferObj(dataMigrateDetail.getDynamicFields(),ClsSubLoanPo.class);
        ClsSubLoanPo loan = zhxSubLoanDao.findSubLoanPoBySubBillNo(uid, migrateLoan.getSubBillNo());
        if (loan == null) {
            zhxSubLoanDao.save(migrateLoan);
        } else {
            LoanConvert.INSTANCE.mergeLoanPO(migrateLoan, loan);
            zhxSubLoanDao.updateWithOptimisticLock(loan);
        }

    }
}
