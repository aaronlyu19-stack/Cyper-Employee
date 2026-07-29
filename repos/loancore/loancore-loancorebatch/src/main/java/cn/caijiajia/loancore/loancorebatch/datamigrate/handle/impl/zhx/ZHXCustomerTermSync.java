package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXClsTermTagDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXTermDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXTermExtDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermExtPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermPo;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermTagPo;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/3/26 4:12 PM
 */
@Component
@Slf4j
public class ZHXCustomerTermSync implements IDataHandleService {

    @Autowired
    private ZHXTermDaoImpl zhxTermDao;
    @Autowired
    private ZHXTermExtDaoImpl zhxTermExtDao;
    @Autowired
    private ZHXClsTermTagDaoImpl zhxClsTermTagDao;
    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private ZHXCustomerSummaryDataRefresh customerSummaryDataRefresh;

    @Override
    @DistLock(lockKeyPreFix = "migrate:zhx:term:", lockKey = "#dataMigrateDetail.uid")
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("zhxLoanMigrate:" + JSONObject.toJSONString(dataMigrateDetail));
        String uid = dataMigrateDetail.getUid();
        JSONObject jsonObject = transferObj(dataMigrateDetail.getDynamicFields());
        ClsTermPo migrateTerm = JSONObject.parseObject(jsonObject.toJSONString(), ClsTermPo.class);
        ClsTermPo term = zhxTermDao.findTermPo(uid, migrateTerm.getTermId());
        if (term == null) {
            zhxTermDao.save(migrateTerm);
        } else {
            LoanConvert.INSTANCE.mergeTermPO(migrateTerm, term);
            zhxTermDao.updateWithOptimisticLock(term);
        }

        if (jsonObject.containsKey("extCreatedAt")) {
            ClsTermExtPo migrateTermExt = transferObj(dataMigrateDetail.getDynamicFields(),ClsTermExtPo.class);
            ClsTermExtPo termExt = zhxTermExtDao.findTermExtPo(uid, migrateTerm.getTermId());
            migrateTermExt.setCreatedAt(jsonObject.getObject("extCreatedAt", Date.class));
            if (termExt == null) {
                zhxTermExtDao.save(migrateTermExt);
            } else {
                LoanConvert.INSTANCE.mergeTermExtPO(migrateTermExt, termExt);
                zhxTermExtDao.updateWithOptimisticLock(termExt);
            }
        }

        if (jsonObject.containsKey("tagCreatedAt")) {
            ClsTermTagPo migrateTermTag = transferObj(dataMigrateDetail.getDynamicFields(), ClsTermTagPo.class);
            ClsTermTagPo termTag = zhxClsTermTagDao.findTermTag(uid, migrateTerm.getTermId());
            migrateTermTag.setCreatedAt(jsonObject.getObject("tagCreatedAt", Date.class));
            if (termTag == null) {
                zhxClsTermTagDao.save(migrateTermTag);
            } else {
                LoanConvert.INSTANCE.mergeTermTagPO(migrateTermTag, termTag);
                zhxClsTermTagDao.updateWithOptimisticLock(termTag);
            }
        }

        try {
            // ~ 统计账户
            customerSummaryDataRefresh.statAccountZHX(uid);
            // ~ 统计客户
            accountRepositoryProxy.statCustomerSummary(uid, null);
        } catch (Exception e) {
            // ignore
        }
    }

}
