package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXTermLogDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.TermLogConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsTermLogPo;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 同步cls_term_log
 * @description: ZHXCustomerTermLogSync - 同步cls_term_log
 * @create: 2025-11-12
 * @author: zfl
 **/
@Component
@Slf4j
public class ZHXCustomerTermLogSync implements IDataHandleService {

    @Autowired
    private ZHXTermLogDaoImpl zhxTermLogDao;

    @Override
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("zhxTermLogMigrate:" + JSONObject.toJSONString(dataMigrateDetail));
        String uid = dataMigrateDetail.getUid();
        JSONObject jsonObject = transferObj(dataMigrateDetail.getDynamicFields());
        ClsTermLogPo migrateTermLog = JSONObject.parseObject(jsonObject.toJSONString(), ClsTermLogPo.class);

        // 根据uid、termId和adjustId查询是否存在
        ClsTermLogPo termLog = zhxTermLogDao.findTermLogByTermIdAndLogUnionId(uid, migrateTermLog.getTermId(), migrateTermLog.getLogUnionId());

        if (termLog == null) {
            // 不存在则新增
            zhxTermLogDao.save(migrateTermLog);
        } else {
            // 存在则合并更新
            TermLogConvert.INSTANCE.mergeTermLogPO(migrateTermLog, termLog);
            zhxTermLogDao.save(termLog);
        }
    }
}
