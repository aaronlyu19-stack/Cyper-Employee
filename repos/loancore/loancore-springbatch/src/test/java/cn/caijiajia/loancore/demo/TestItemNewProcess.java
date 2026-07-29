package cn.caijiajia.loancore.demo;

import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;

import java.util.List;

public class TestItemNewProcess extends AbstractBatchJobDataItemProcess<TestBo,TestBo> {

  @Override
  protected TestBo doProcess(TestBo testBo) {
    return null;
  }
}
