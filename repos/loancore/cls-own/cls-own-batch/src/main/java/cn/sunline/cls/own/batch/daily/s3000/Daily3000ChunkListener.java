package cn.sunline.cls.own.batch.daily.s3000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.own.batch.common.BatchConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ChunkListener;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.item.Chunk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("daily3000ChunkListener")
public class Daily3000ChunkListener implements ChunkListener {
  private Logger logger = LoggerFactory.getLogger(getClass());
  @Autowired
  private LoanCoreAppConfig loanCoreAppConfig;
  @Autowired
  private LoanInfo3000Service loanInfo3000Service;

  @Override
  public void beforeChunk(ChunkContext context) {
    if (!loanCoreAppConfig.getDailyJobCfgBo().getDaily3000ErrorReload()) {
      return;
    }
    Chunk inputs = (Chunk) context.getAttribute(BatchConstants.INPUTS_KEY);
    Object exception = context.getAttribute(BatchConstants.ROLLBACK_EXCEPTION);
    if (inputs == null || exception == null || !(exception instanceof Throwable)) {
      return;
    }
    List<LineItem> items = inputs.getItems();
    for (LineItem<LoanInfo> item : items) {
      //处理异常重试的场景
      LoanInfo lineObject = item.getLineObject();
      LoanInfo loanInfo = loanInfo3000Service.loadItemByKey(lineObject.getLoan().getBillNo());
      logger.info("daily3000ChunkListener oldVersion={} dbVersion={}", lineObject.getLoan().getJpaVersion(), loanInfo.getLoan().getJpaVersion());
      item.setLineObject(loanInfo);
    }
  }

  @Override
  public void afterChunk(ChunkContext context) {

  }

  @Override
  public void afterChunkError(ChunkContext context) {

  }
}
