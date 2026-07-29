package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.RepayInputBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 请求组装-sparkling策略化
 * 对应bizflow-P00003
 */
@Slf4j
@Service("PS100031")
public class RepayTrialBizFlowPS100031Service extends BaseOrderRepayTrialBizFlowProcess {
  @Autowired
  private RepaySparkingService repaySparkingService;

  @Override
  protected ProcessResult process(OrderRepayBizFlowContext repayBizFlowContext) {
    return createSuccessProcessResult();
  }

  @Override
  public String getName() {
    return "PS100031-sparkl请求组装";
  }

  @Override
  protected void initFacts(ProcessContext<OrderRepayBizFlowContext> processContext, OrderRepayBizFlowContext repayBizFlowContext) {
    BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getRepaymentTrialBo();
    RepayInputBo repayInputBo = repaySparkingService.buildRepayInputBo(repayBizFlowContext.getLogId(), repaymentTrialBo, null, false);
    repayBizFlowContext.setRepayInputBo(repayInputBo);
    repayBizFlowContext.setSparklingStartTime(System.currentTimeMillis());
    processContext.addFact("REPAY", repayInputBo);
    processContext.addFact("uid", getUid(repaymentTrialBo));
  }

  private String getUid(BizFlowRepaymentTrialBo repaymentTrialBo) {
    try {
      return repaymentTrialBo.getOrderList().get(0).getUid();
    } catch (Exception e) {
      log.warn("uid获取异常", e);
      return "";
    }
  }

}
