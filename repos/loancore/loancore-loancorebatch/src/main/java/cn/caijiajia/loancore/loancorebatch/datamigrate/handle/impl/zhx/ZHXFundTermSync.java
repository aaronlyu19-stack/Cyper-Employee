package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXTermExtDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXTermFundDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermFundPo;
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
public class ZHXFundTermSync  implements IDataHandleService {

    @Autowired
    private ZHXTermFundDaoImpl zhxTermFundDao;
    @Autowired
    private ZHXTermExtDaoImpl zhxTermExtDao;

    @Override
    @DistLock(lockKeyPreFix = "migrate:zhx:termFund:", lockKey = "#dataMigrateDetail.uid")
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("zhxLoanMigrate:" + JSONObject.toJSONString(dataMigrateDetail));
        String uid = dataMigrateDetail.getUid();
        ClsTermFundPo migrateTermFund = transferObj(dataMigrateDetail.getDynamicFields(),ClsTermFundPo.class);
        ClsTermFundPo term = zhxTermFundDao.findTermFundPo(uid, migrateTermFund.getTermId());
        if (term == null) {
            zhxTermFundDao.save(migrateTermFund);
        } else {
            LoanConvert.INSTANCE.mergeTermFundPO(migrateTermFund, term);
            zhxTermFundDao.updateWithOptimisticLock(term);
        }
    }

}
