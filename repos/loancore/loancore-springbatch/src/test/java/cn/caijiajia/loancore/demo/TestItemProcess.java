package cn.caijiajia.loancore.demo;

import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;

public class TestItemProcess extends AbstractBatchJobDataItemProcess<TestBo,TestBo> {

  @Override
  protected TestBo doProcess(TestBo testBo) {
//    System.out.println("*****");
    return testBo;
  }
}
