package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXSubTermDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsSubTermPo;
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
public class ZHXCustomerSubTermSync implements IDataHandleService {


    @Autowired
    private ZHXSubTermDaoImpl zhxSubTermDao;
    @Override
    @DistLock(lockKeyPreFix = "migrate:zhx:subTerm:", lockKey = "#dataMigrateDetail.uid")
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("zhxLoanMigrate:" + JSONObject.toJSONString(dataMigrateDetail));
        String uid = dataMigrateDetail.getUid();
        ClsSubTermPo migrateTerm = transferObj(dataMigrateDetail.getDynamicFields(),ClsSubTermPo.class);
        ClsSubTermPo term = zhxSubTermDao.findSubTermPoByTermId(uid, migrateTerm.getTermId());
        if (term == null) {
            zhxSubTermDao.save(migrateTerm);
        } else {
            LoanConvert.INSTANCE.mergeTermPO(migrateTerm, term);
            zhxSubTermDao.updateWithOptimisticLock(term);
        }

    }
}
