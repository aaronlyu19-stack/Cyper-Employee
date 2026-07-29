package cn.caijiajia.loancore.component.service.repay.trial.impl;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import cn.caijiajia.loancore.component.service.repay.trial.IRepayCalculatorService;
import cn.caijiajia.loancore.component.service.repay.trial.RepayTrialType;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import org.springframework.stereotype.Component;

@Component
public class AfterEarlyRepayServiceImpl implements IRepayCalculatorService {

  @Override
  public void calculator(RepayOrderContext repayOrderContext) {
    throw new LoanBizException(ErrorResponseEnum.REPAY_SCENE_UN_SUPPORT, "不支持的还款场景: AFTER_EARLY_REPAY");
  }

  @Override
  public RepayTrialType repayTrialType() {
    return RepayTrialType.AFTER_EARLY_REPAY;
  }
}
