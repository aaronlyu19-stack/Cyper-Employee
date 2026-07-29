package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXSubTermFundDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubTermFundPo;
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
public class ZHXFundSubTermSync  implements IDataHandleService {


    @Autowired
    private ZHXSubTermFundDaoImpl zhxSubTermFundDao;
    @Override
    @DistLock(lockKeyPreFix = "migrate:zhx:subTermFund:", lockKey = "#dataMigrateDetail.uid")
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("zhxLoanMigrate:" + JSONObject.toJSONString(dataMigrateDetail));
        String uid = dataMigrateDetail.getUid();
        ClsSubTermFundPo migrateTermFund = transferObj(dataMigrateDetail.getDynamicFields(),ClsSubTermFundPo.class);
        ClsSubTermFundPo term = zhxSubTermFundDao.findSubTermPoByTermId(uid, migrateTermFund.getTermId());
        if (term == null) {
            zhxSubTermFundDao.save(migrateTermFund);
        } else {
            LoanConvert.INSTANCE.mergeTermFundPO(migrateTermFund, term);
            zhxSubTermFundDao.updateWithOptimisticLock(term);
        }

    }
}
