package cn.caijiajia.loancore.demo;

import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemWriter;

import java.util.List;

public class TestItemWriter extends AbstractBatchJobDataItemWriter<TestBo,TestBo> {

  @Override
  protected void doWrite(List<? extends TestBo> list) {
    System.out.println("write");
  }
}
