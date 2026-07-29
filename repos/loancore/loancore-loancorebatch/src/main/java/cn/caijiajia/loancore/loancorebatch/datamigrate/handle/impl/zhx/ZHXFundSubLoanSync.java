package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXSubLoanFundDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubLoanFundPo;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/3/26 4:13 PM
 */
@Component
@Slf4j
public class ZHXFundSubLoanSync  implements IDataHandleService {

    @Autowired
    private ZHXSubLoanFundDaoImpl zhxSubLoanFundDao;

    @Override
    @DistLock(lockKeyPreFix = "migrate:zhx:subLoanFund:", lockKey = "#dataMigrateDetail.uid")
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("zhxSubLoanFundMigrate:" + JSONObject.toJSONString(dataMigrateDetail));
        String uid = dataMigrateDetail.getUid();
        ClsSubLoanFundPo migrateLoanFund = transferObj(dataMigrateDetail.getDynamicFields(),ClsSubLoanFundPo.class);
        ClsSubLoanFundPo loanFund = zhxSubLoanFundDao.findSubLoanFundPoBySubBillNo(uid, migrateLoanFund.getSubBillNo());
        if (loanFund == null) {
            zhxSubLoanFundDao.save(migrateLoanFund);
        } else {
            LoanConvert.INSTANCE.mergeLoanFundPO(migrateLoanFund, loanFund);
            zhxSubLoanFundDao.updateWithOptimisticLock(loanFund);
        }

    }
}
