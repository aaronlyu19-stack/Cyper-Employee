package cn.sunline.cls.own.batch.daily.s6001;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.own.batch.common.BatchConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ChunkListener;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.item.Chunk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Component("stmt6001ChunkListener")
public class Stmt6001ChunkListener implements ChunkListener {
  private Logger logger = LoggerFactory.getLogger(getClass());
  @PersistenceContext(unitName = "default")
  protected EntityManager em;
  @Autowired
  private LoanCoreAppConfig loanCoreAppConfig;

  @Override
  public void beforeChunk(ChunkContext context) {
    if (!loanCoreAppConfig.getDailyJobCfgBo().getDaily6001StmtErrorReload()) {
      return;
    }
    Chunk inputs = (Chunk) context.getAttribute(BatchConstants.INPUTS_KEY);
    Object exception = context.getAttribute(BatchConstants.ROLLBACK_EXCEPTION);
    if (inputs == null || exception == null || !(exception instanceof Throwable)) {
      return;
    }
    List<LineItem> items = inputs.getItems();
    for (LineItem<ClsStmt> item : items) {
      //处理异常重试的场景
      ClsStmt clsStmt = em.find(ClsStmt.class, item.getLineObject().getId());
      logger.info("stmt6001ChunkListener oldVersion={} dbVersion={}", item.getLineObject().getJpaVersion(), clsStmt.getJpaVersion());
      item.setLineObject(clsStmt);
    }
  }

  @Override
  public void afterChunk(ChunkContext context) {

  }

  @Override
  public void afterChunkError(ChunkContext context) {
  }
}
