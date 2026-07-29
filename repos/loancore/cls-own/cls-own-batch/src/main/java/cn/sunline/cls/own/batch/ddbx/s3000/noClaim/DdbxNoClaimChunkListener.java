package cn.sunline.cls.own.batch.ddbx.s3000.noClaim;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.own.batch.common.BatchConstants;
import cn.sunline.cls.own.batch.daily.s6000.LoanInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ChunkListener;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.item.Chunk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("ddbxNoClaimChunkListener")
public class DdbxNoClaimChunkListener implements ChunkListener {
  private Logger logger = LoggerFactory.getLogger(getClass());
  @Autowired
  private LoanInfoService loanInfoService;

  @Override
  public void beforeChunk(ChunkContext context) {
    Chunk inputs = (Chunk) context.getAttribute(BatchConstants.INPUTS_KEY);
    Object exception = context.getAttribute(BatchConstants.ROLLBACK_EXCEPTION);
    if (inputs == null || exception == null || !(exception instanceof Throwable)) {
      return;
    }
    List<LineItem> items = inputs.getItems();
    for(LineItem<NoClaimItem> item : items){
      //处理异常重试的场景
        NoClaimItem lineObject = item.getLineObject();
        String key = lineObject.getClsLoan().getBillNo();
        NoClaimItem noClaimItem = loanInfoService.ddbxNoClaimLoadItemByKey(key);
        logger.info("ddbxNoClaimChunkListener inputKey={}", key);
        item.setLineObject(noClaimItem);
    }
  }

  @Override
  public void afterChunk(ChunkContext context) {

  }

  @Override
  public void afterChunkError(ChunkContext context) {

  }
}
