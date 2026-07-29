package cn.sunline.cls.own.batch.datafix.impl;

import cn.sunline.cls.base.facility.common.BaseTxService;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.infrastructure.server.repos.RClsLoanAcct;
import cn.sunline.cls.infrastructure.server.repos.RClsStmt;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.batch.datafix.IDataFixService;
import cn.sunline.cls.own.batch.datamigrate.DataMigrateTaskService;
import cn.sunline.cls.own.batch.datamigrate.enums.DataMigrateDetailStatus;
import cn.sunline.cls.param.enums.RepayStatus;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * desc:存量还享花用户出账日更新
 *
 * @author 1+7
 * @date 2024/5/31 2:56 PM
 */
@Component
public class StmtDayUpdateService implements IDataFixService {

    /**
     * log
     */
    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private DataMigrateTaskService dataMigrateTaskService;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    @PersistenceContext(unitName = "default")
    private EntityManager clsEm;
    @Autowired
    private RClsLoanAcct rClsLoanAcct;
    @Autowired
    private RClsStmt rClsStmt;

    private QClsLoanAcct qClsLoanAcct = QClsLoanAcct.clsLoanAcct;
    private QClsStmt qClsStmt = QClsStmt.clsStmt;

    @Override
    public void doFix(DataMigrateDetail dataMigrateDetail) {
        baseTxService.accept(dataMigrateDetail, (DataMigrateDetail detail) -> {
            try {
                String uid = detail.getUid();
                // 订单uid修复数据
                this.process(uid);
                // 更新明细处理状态
                detail.setHandleStatus(DataMigrateDetailStatus.SUCCESS.name());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            } catch (Exception e) {
                log.warn("stmtDay update error,uid：{}", detail.getUid(), e);
                detail.setHandleStatus(DataMigrateDetailStatus.FAILED.name());
                detail.setComment(e.getMessage());
                dataMigrateTaskService.saveSyncDataDetail(detail);
            }
        });

    }

    private void process(String uid) {
        ClsLoanAcct clsLoanAcct = new JPAQueryFactory(clsEm).selectFrom(qClsLoanAcct).where(qClsLoanAcct.uid.eq(uid).and(qClsLoanAcct.productGroupCd.eq("DCP_GROUP"))).fetchFirst();
        if (clsLoanAcct == null) {
            log.info("对应DCP账户不存在,uid:{}", uid);
            return;
        }
        Map<Integer, Integer> stmtAndRepayDayMappingConfig =  loanCoreAppConfig.getStmtAndRepayDayMappingConfig();
        if (MapUtils.isEmpty(stmtAndRepayDayMappingConfig) || !stmtAndRepayDayMappingConfig.containsKey(clsLoanAcct.getPmtDay())) {
            log.info("对应还款日出账日配置不存在,uid:{},pmtDay:{}", uid, clsLoanAcct.getPmtDay());
            return;
        }
        Integer pmtDay = clsLoanAcct.getPmtDay();
        Integer stmtDay = stmtAndRepayDayMappingConfig.get(pmtDay);
        clsLoanAcct.setStmtDay(stmtDay);
        rClsLoanAcct.save(clsLoanAcct);

        Date bizDate = new Date();
        List<ClsStmt> stmts = new JPAQueryFactory(clsEm).selectFrom(qClsStmt).where(qClsStmt.uid.eq(uid).and(qClsStmt.stmtDate.after(bizDate).and(qClsStmt.repayStatus.notEqualsIgnoreCase(RepayStatus.S.name())))).fetch();
        if (CollectionUtils.isEmpty(stmts)) {
            log.info("无待更新账期,uid:{}", uid);
            return;
        }
        stmts.forEach(e -> {
            DateTime pmtDueDate = new DateTime(e.getPmtDueDate());
            Date stmtDate = buildStmtDate(stmtDay, new Date(), pmtDueDate).toDate();
            if (stmtDate.after(bizDate)) {
                e.setStmtDate(stmtDate);
                rClsStmt.save(e);
            }
        });
    }

    /**
     * 【只用于洗历史数据，本方法最终返回的出账日可能小于当前日期】
     * 根据配置出账日,业务时间和还款日计算出账日
     * 1. 根据还款日的月和配置出账日计算出账日
     * 2. 如果出账日大于还款日,出账日提前一个月
     * 3. 如果出账日大于还款日或小于业务时间,抛异常
     * @param stmtDay 出账日
     * @param bizDate 业务日期
     * @param pmtDateTime 还款日
     * @return 出账日期
     */
    private static DateTime buildStmtDate(Integer stmtDay, Date bizDate, DateTime pmtDateTime){
        DateTime stmtDateTime = pmtDateTime.dayOfMonth().setCopy(stmtDay);
        if (stmtDateTime.isAfter(pmtDateTime)) {
            stmtDateTime = stmtDateTime.minusMonths(1);
        }
        DateTime bizDateTime = new DateTime(bizDate);
        if (stmtDateTime.isAfter(pmtDateTime)) {
            RespCode.E_001.exception(String.format("出账日计算错误,stmtDateTime:%s,pmtDateTime:%s,bizDateTime:%s", stmtDateTime, pmtDateTime, bizDateTime));
        }
        return stmtDateTime;
    }
}
