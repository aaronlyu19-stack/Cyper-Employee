package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXLoanLogDaoImpl;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.LoanConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.po.ClsLoanLogPo;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 同步cls_loan_log
 * @description: ZHXCustomerLoanLogSync - 同步cls_loan_log
 * @author: zfl
 * @create: 2025-11-11 17:53
 **/
@Component
@Slf4j
public class ZHXCustomerLoanLogSync implements IDataHandleService {

    @Autowired
    private ZHXLoanLogDaoImpl zhxLoanLogDao;

    @Override
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("zhxLoanLogMigrate:" + JSONObject.toJSONString(dataMigrateDetail));
        String uid = dataMigrateDetail.getUid();
        JSONObject jsonObject = transferObj(dataMigrateDetail.getDynamicFields());
        ClsLoanLogPo migrateLoanLog = JSONObject.parseObject(jsonObject.toJSONString(), ClsLoanLogPo.class);

        // 根据uid、billNo和adjustId查询是否存在
        ClsLoanLogPo loanLog = zhxLoanLogDao.findLoanLogByLogUnionId(uid, migrateLoanLog.getLogUnionId());

        if (loanLog == null) {
            // 不存在则新增
            zhxLoanLogDao.save(migrateLoanLog);
        } else {
            // 存在则合并更新
            LoanConvert.INSTANCE.mergeLoanLogPO(migrateLoanLog, loanLog);
            zhxLoanLogDao.save(loanLog);
        }
    }
}
