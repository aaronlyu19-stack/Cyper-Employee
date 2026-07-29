package cn.sunline.cls.own.batch.daily.s6000;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.own.batch.common.BatchConstants;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ChunkListener;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.item.Chunk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component("daily6000ChunkListener")
public class Daily6000ChunkListener implements ChunkListener {
  private Logger logger = LoggerFactory.getLogger(getClass());
  @Autowired
  private LoanInfoService loanInfoService;
  @Autowired
  private LoanCoreAppConfig loanCoreAppConfig;

  @Override
  public void beforeChunk(ChunkContext context) {
    if (!loanCoreAppConfig.getDailyJobCfgBo().getDaily6000ErrorReload()) {
      return;
    }
    Chunk inputs = (Chunk) context.getAttribute(BatchConstants.INPUTS_KEY);
    Object exception = context.getAttribute(BatchConstants.ROLLBACK_EXCEPTION);
    if (inputs == null || exception == null || !(exception instanceof Throwable)) {
      return;
    }
    List<LineItem> items = inputs.getItems();
    for(LineItem<List<LoanInfo>> item : items){
      //处理异常重试的场景
        List<LoanInfo> lineObject = item.getLineObject();
        List<Long> keys = lineObject.stream().map(it -> it.getLoan().getId()).collect(Collectors.toList());
        List<LoanInfo> loanInfos = loanInfoService.loadItemByKey(keys);
        List<Long> dbIds = loanInfos.stream().map(it -> it.getLoan().getId()).collect(Collectors.toList());
        logger.info("daily6000ChunkListener inputIds={} dbIds={}", DataProcUtils.append(keys), DataProcUtils.append(dbIds));
        item.setLineObject(loanInfos);
    }
  }

  @Override
  public void afterChunk(ChunkContext context) {

  }

  @Override
  public void afterChunkError(ChunkContext context) {

  }
}
