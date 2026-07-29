package cn.sunline.cls.own.batch.tools;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.base.facility.aspect.executetime.ExecuteTime;
import cn.sunline.cls.base.facility.manager.StmtManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.cls.own.batch.daily.s6001.R6001StmtProc;
import cn.sunline.cls.own.batch.daily.s6001.W6001StmtProc;
import cn.sunline.cls.param.enums.StmtStatus;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 测试环境和单元测试用.
 * 生产环境不能用.
 */
@Service
public class Daily6001StmtProcessService {
  private Logger logger = LoggerFactory.getLogger(getClass());
  @PersistenceContext(unitName = "default")
  protected EntityManager em;
  @Autowired
  private PrepareContext prepareContext;
  @Autowired
  private LoanInquirer loanInquirer;
  @Autowired
  private StmtManager stmtManager;
  @Autowired
  private BatchStatusFacility batchFacility;
  @Autowired
  private PlatformTransactionManager transactionManager;

  @Transactional
  @ExecuteTime(name = "dailyJob:processStmt", logKey = "DAILY_JOB_EXEUTE_TIME", desc = "日切任务执行时间监控")
  public void process(List<Long> stmtId) {
    TransactionStatus transaction = transactionManager.getTransaction(new DefaultTransactionDefinition());
    try {
      List<ClsStmt> stmts = stmtId.stream().map(it -> loadItemByKey(it)).collect(Collectors.toList());
      try {
        processStmt(stmts);
      } catch (Exception ex) {
        logger.error("Start process daily60001 {} w6001StmtProc error.", DataProcUtils.append(stmtId));
        throw new CjjServerException(ex);
      }
      em.flush();
      transactionManager.commit(transaction);
    }catch (Exception ex){
      logger.error("Start process daily60001 {} {} error.", ex);
      transactionManager.rollback(transaction);
    }
  }

  private void processStmt(List<ClsStmt> items) {
    Set<String> accnos = new HashSet<String>();
    Map<String, ClsStmt> stmts = new HashMap<String, ClsStmt>(KcNumberUtils.preventDilatation(items.size()));
    for (ClsStmt stmt : items) {
      // 业务日期为账单日当天更新账单状态为已出账单
      if (batchFacility.shouldProcess(DateUtils.addDays(stmt.getStmtDate(), -1))) {
        stmt.setStmtStatus(StmtStatus.N);
      }
      accnos.add(stmt.getLoanAcctNo());
      stmts.put(stmt.getStmtNo() + stmt.getLoanAcctNo(), stmt);
    }

    List<ClsTerm> allTerms = loanInquirer.findLendingTermByContrNos(accnos);
    for (ClsTerm term : allTerms) {
      stmtManager.updateStmtStatus(stmts.get(term.getStmtNo() + term.getLoanAcctNo()), term);
    }
  }

  public ClsStmt loadItemByKey(Long key) {
    KC.threadLocal.setCurrentOrg(Constants.ORG);
    return em.find(ClsStmt.class, key);
  }
}
