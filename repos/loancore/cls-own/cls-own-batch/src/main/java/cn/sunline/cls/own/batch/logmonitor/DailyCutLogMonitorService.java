package cn.sunline.cls.own.batch.logmonitor;

import cn.sunline.batch.infrastructure.shared.enums.JobStatusDef;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import cn.sunline.cls.own.service.api.logmonitor.DailyCutLogInfo;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.LogMonitorKey;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.dbs.infrastructure.server.repos.RKbSystemStatus;
import cn.sunline.dbs.infrastructure.shared.model.KbSystemStatus;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2021/01/11 17:21
 */

@Service
public class DailyCutLogMonitorService {

    //@Autowired
   // private BatchStatusFacility batchFacility;
    @Autowired
    private SystemStatusService systemStatusService;

    @Autowired
    private LCLogMonitorUtils LCLogMonitorUtils;
    @Autowired
    private RKbSystemStatus rSystemStatus;

    @PersistenceContext(unitName = "default")
    protected EntityManager em;

    QClsTerm qClsTerm = QClsTerm.clsTerm;
    QClsLoan qClsLoan = QClsLoan.clsLoan;


    public void cutDayLogMonitor(){
        Date bizDate = systemStatusService.getSystemStatus().getBizDate();
        int difDay = dateCompare(DateUtils.now(),bizDate);
        if(difDay != 0){
            LCLogMonitorUtils.logMonitor(LogMonitorKey.LOAN_CORE_CUT_DAY_INCOMPLETE);
        }
    }

    /**
     * 跑批任务是否完成
     */
    public void dailyCutDayLogMonitor(){
        KbSystemStatus systemStatus = rSystemStatus.findByOrg(KC.threadLocal.getCurrentOrg());
        int difDay = dateCompare(DateUtils.now(),systemStatus.getBusinessDate());
        DailyCutLogInfo dailyCutLogInfo = new DailyCutLogInfo();
        dailyCutLogInfo.setJobId("checkDailyCutDay");
        dailyCutLogInfo.setJobStatus(difDay == 0 ? JobStatusDef.COMPLETED.name() : JobStatusDef.UNKNOWN.name());
        dailyCutLogInfo.setCompletedTime(DateUtils.format(systemStatus.getUpdatedAt(), cn.sunline.cls.base.facility.util.DateUtils.YYYY_MM_DD_HH_MM_SS));
        dailyCutLogInfo.setBizKey(LogMonitorKey.LOAN_CORE_DAILY_CUT_LOG_MONITOR.getKey());
        dailyCutLogInfo.setDesc(LogMonitorKey.LOAN_CORE_DAILY_CUT_LOG_MONITOR.getDesc());
        LCLogMonitorUtils.logMonitor(dailyCutLogInfo);
    }

    public void unArcuLogMonitor(){
        List<Tuple> tuples = new JPAQueryFactory(em).select(qClsTerm.termId, qClsLoan.loanStatus)
                .from(qClsTerm).innerJoin(qClsLoan).on(qClsTerm.billNo.eq(qClsLoan.billNo))
                .where(qClsTerm.pmtDueDate.eq(DateUtils.addDays(systemStatusService.getSystemStatus().getBizDate(),-1)),
                        qClsTerm.termStatus.eq(TermStatus.U)).fetch();

        long totalUnArcuTerms = 0;
        if(!CollectionUtils.isEmpty(tuples)){
            totalUnArcuTerms = tuples.stream().filter(tuple -> !(tuple.get(1, LoanStatus.class).equals(LoanStatus.R)) && !(tuple.get(1, LoanStatus.class).equals(LoanStatus.E))).count();
        }
        if(totalUnArcuTerms >0){
            LCLogMonitorUtils.logMonitor(LogMonitorKey.LOAN_CORE_DUE_HAVE_UNARCU, LogMonitorKey.LOAN_CORE_DUE_HAVE_UNARCU.getDesc() + totalUnArcuTerms +"笔");
        }

    }

    /**
     * 检查是否有逾期未结转
     */
    public void dailyUnArcuLogMonitor(){
        List<Tuple> tuples = new JPAQueryFactory(em).select(qClsTerm.termId, qClsLoan.loanStatus)
                .from(qClsTerm).innerJoin(qClsLoan).on(qClsTerm.billNo.eq(qClsLoan.billNo))
                .where(qClsTerm.pmtDueDate.eq(DateUtils.addDays(systemStatusService.getSystemStatus().getBizDate(),-1)),
                        qClsTerm.termStatus.eq(TermStatus.U)).fetch();
        long totalUnArcuTerms = 0;
        if(!CollectionUtils.isEmpty(tuples)){
            totalUnArcuTerms = tuples.stream().filter(tuple -> !(Objects.equals(tuple.get(1, LoanStatus.class), LoanStatus.R))
                    && !(Objects.equals(tuple.get(1, LoanStatus.class), LoanStatus.E))).count();
        }
        DailyCutLogInfo dailyCutLogInfo = new DailyCutLogInfo();
        dailyCutLogInfo.setJobId("checkDailyUnArcu");
        dailyCutLogInfo.setJobStatus(totalUnArcuTerms == 0 ? JobStatusDef.COMPLETED.name() : JobStatusDef.UNKNOWN.name());
        dailyCutLogInfo.setUnCompletedNums(totalUnArcuTerms);
        dailyCutLogInfo.setBizKey(LogMonitorKey.LOAN_CORE_DAILY_CUT_LOG_MONITOR.getKey());
        dailyCutLogInfo.setDesc(LogMonitorKey.LOAN_CORE_DAILY_CUT_LOG_MONITOR.getDesc());
        LCLogMonitorUtils.logMonitor(dailyCutLogInfo);
    }

    public void calDailyBatchLogMonitor(){
            LCLogMonitorUtils.logMonitor(LogMonitorKey.LOAN_CORE_DAILY_BATCH_INCOMPLETE);
    }

    public static int dateCompare(Date date1, Date date2) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date dateFirst = null;
        try {
            dateFirst = dateFormat.parse(dateFormat.format(date1));
            Date dateLast = dateFormat.parse(dateFormat.format(date2));

            if (dateFirst.after(dateLast)) {
                return 1;
            } else if (dateFirst.before(dateLast)) {
                return -1;
            }
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }

}
