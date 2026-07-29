package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.ILoanTagDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanTagDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXLoanDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanPo;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/3/26 4:05 PM
 */
@Component
@Slf4j
public class ZHXCustomerLoanSync implements IDataHandleService {

    @Autowired
    private ZHXLoanDaoImpl zhxLoanDao;
    @Autowired
    private DaoFactory daoFactory;

    @Override
    @DistLock(lockKeyPreFix = "migrate:zhx:loan:", lockKey = "#dataMigrateDetail.uid")
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("zhxLoanMigrate:" + JSONObject.toJSONString(dataMigrateDetail));
        String uid = dataMigrateDetail.getUid();
        JSONObject jsonObject = transferObj(dataMigrateDetail.getDynamicFields());
        ClsLoanPo migrateLoan = JSONObject.parseObject(jsonObject.toJSONString(), ClsLoanPo.class);
        ClsLoanPo loan = zhxLoanDao.findLoanByBillNo(uid, migrateLoan.getBillNo());
        if (loan == null) {
            zhxLoanDao.save(migrateLoan);
        } else {
            LoanConvert.INSTANCE.mergeLoanPO(migrateLoan, loan);
            zhxLoanDao.updateWithOptimisticLock(loan);
        }
        if (jsonObject.containsKey("tagCreatedAt")) {
            LoanTagDO migrateLoanTag = transferObj(dataMigrateDetail.getDynamicFields(),LoanTagDO.class);
            ILoanTagDao loanTagDao = daoFactory.getDao(ILoanTagDao.class);
            migrateLoanTag.setCreatedAt(jsonObject.getObject("tagCreatedAt", LocalDateTime.class));
            LoanTagDO loanTag = loanTagDao.findLoanTag(uid, migrateLoanTag.getBillNo());
            if (loanTag == null) {
                loanTagDao.save(migrateLoanTag);
            } else {
                LoanConvert.INSTANCE.mergeLoanTagPO(migrateLoanTag, loanTag);
                loanTagDao.save(loanTag);
            }

        }
    }
}
