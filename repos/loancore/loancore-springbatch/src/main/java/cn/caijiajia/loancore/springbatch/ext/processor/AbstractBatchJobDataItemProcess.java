package cn.caijiajia.loancore.springbatch.ext.processor;

import cn.caijiajia.loancore.springbatch.data.ProcessData;
import org.springframework.batch.item.ItemProcessor;

import java.util.Objects;

public abstract class AbstractBatchJobDataItemProcess<T,R> implements ItemProcessor<ProcessData<T,R>,ProcessData<T,R>> {

  @Override
  public ProcessData<T,R> process(ProcessData<T,R> processData) throws Exception {
    T readData = processData.getReadData();
    if(Objects.nonNull(readData)){
      R rs = doProcess(readData);
      processData.setWriteDate(rs);
    }
    return processData;
  }

  protected abstract R doProcess(T t);
}