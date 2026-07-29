package cn.sunline.cls.own.batch.penAcru;

import cn.sunline.batch.task.reader.file.struct.LineItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.own.batch.common.BatchConstants;
import cn.sunline.cls.own.batch.common.DataProcUtils;
import cn.sunline.cls.own.batch.daily.s6000.LoanInfoService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.ChunkListener;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.item.Chunk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component("penAcruChunkListener")
public class PenAcruChunkListener implements ChunkListener {
  private Logger logger = LoggerFactory.getLogger(getClass());
  @Autowired
  private PenAcruService penAcruService;

  @Override
  public void beforeChunk(ChunkContext context) {
    Chunk inputs = (Chunk) context.getAttribute(BatchConstants.INPUTS_KEY);
    Object exception = context.getAttribute(BatchConstants.ROLLBACK_EXCEPTION);
    if (inputs == null || exception == null || !(exception instanceof Throwable)) {
      return;
    }
    List<LineItem> items = inputs.getItems();
    for(LineItem<List<LoanInfo>> item : items){
      //处理异常重试的场景
        List<LoanInfo> lineObject = item.getLineObject();
        List<String> keys = lineObject.stream().map(it -> it.getOrder().getOrderId()).collect(Collectors.toList());
        List<LoanInfo> loanInfos = penAcruService.loadItemByKey(keys.get(0));
        String keyStr= StringUtils.join(keys,",");
        logger.info("dailyPre6000ChunkListener inputIds={}", keyStr);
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
