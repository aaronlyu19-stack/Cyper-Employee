package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BillRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.RepayInputBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 请求组装-sparkling策略化
 * 对应bizflow-P00003
 */
@Slf4j
@Service("PS200041")
public class RepayTrialBizFlowPS200041Service extends BaseBillRepayTrialBizFlowProcess {

  @Autowired
  private RepaySparkingService repaySparkingService;

  @Override
  protected ProcessResult process(BillRepayBizFlowContext repayBizFlowContext) {
    return createSuccessProcessResult();
  }

  @Override
  public String getName() {
    return "PS200041-sparkl请求组装";
  }

  @Override
  protected void initFacts(ProcessContext<BillRepayBizFlowContext> processContext, BillRepayBizFlowContext repayBizFlowContext) {
    BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getRepaymentTrialBo();
    RepayInputBo repayInputBo = repaySparkingService.buildRepayInputBo(
        repayBizFlowContext.getLogId(), repaymentTrialBo, repayBizFlowContext.getRepayCoupon(), true);
    repayBizFlowContext.setRepayInputBo(repayInputBo);
    repayBizFlowContext.setSparklingStartTime(System.currentTimeMillis());//设置开始时间戳
    processContext.addFact("REPAY", repayBizFlowContext.getRepayInputBo());
    processContext.addFact("uid", repaymentTrialBo.getUid());
  }


}
