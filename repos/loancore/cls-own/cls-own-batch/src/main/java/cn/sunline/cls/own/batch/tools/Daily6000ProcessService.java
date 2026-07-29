package cn.sunline.cls.own.batch.tools;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.cls.own.batch.daily.s6000.LoanInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.*;

/**
 * 测试环境和单元测试用.
 * 生产环境不能用.
 */
public class Daily6000ProcessService {
  private Logger logger = LoggerFactory.getLogger(getClass());
  @PersistenceContext(unitName = "default")
  protected EntityManager em;
  @Autowired
  private LoanInfoService loanInfoService;
  @Autowired
  private PlatformTransactionManager platformTransactionManager;

  private List<ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>>> delegates;

  @Transactional
  public void process(List<Long> clsLoanIds) {
    TransactionStatus transaction = platformTransactionManager.getTransaction(new DefaultTransactionDefinition());
    try {
      LineItem<List<LoanInfo>> line = new LineItem<>();
      line.setLineNumber(1L);
      line.setLineObject(loadItemByKey(clsLoanIds));
      delegates.forEach(it -> {
        try {
          it.process(line);
        } catch (Exception ex) {
          logger.error("Start process daily6000 {} {} error.", DataProcUtils.append(clsLoanIds), it.getClass().getSimpleName());
          throw new CjjServerException(ex);
        }
      });
      em.flush();
      platformTransactionManager.commit(transaction);
    }catch (Exception ex){
      logger.error("Start process daily6000 {} {} error.", ex);
      platformTransactionManager.rollback(transaction);
    }
  }

  public List<LoanInfo> loadItemByKey(List<Long> keys) {
    List<LoanInfo> loanInfos = loanInfoService.loadItemByKey(keys);
    return loanInfos;
  }

  public void setDelegates(List<ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>>> delegates) {
    this.delegates = delegates;
  }

}
