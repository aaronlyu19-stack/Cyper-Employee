package cn.caijiajia.loancore.component.service.repay.trial.impl;

import cn.caijiajia.loancore.component.service.repay.trial.RepayTrialType;
import org.springframework.stereotype.Component;

@Component
public class DueRepayServiceImpl extends NormalRepayService {
  @Override
  public RepayTrialType repayTrialType() {
    return RepayTrialType.DUE_REPAY;
  }
}
