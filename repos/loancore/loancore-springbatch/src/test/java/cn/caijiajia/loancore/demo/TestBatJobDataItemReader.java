package cn.caijiajia.loancore.demo;

import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.ext.processor.reader.file.AbstractBatchJobDataItemFileReader;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TestBatJobDataItemReader extends AbstractBatchJobDataItemFileReader<TestBo,TestBo> {


  public TestBatJobDataItemReader(Integer theadNum, Integer podNum) {
    super(theadNum, podNum);
  }

  @Override
  protected TestBo transform(String var1, BatchJobData jobData) {
//    System.out.println("reade&&&&&&&&&&&&&&reade");
    return new TestBo(var1,var1+"name");
  }
}
