package cn.caijiajia.loancore.component.service.repay.trial.impl;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import cn.caijiajia.loancore.component.service.repay.trial.RepayTrialType;
import cn.caijiajia.loancore.component.service.repay.trial.IRepayCalculatorService;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import org.springframework.stereotype.Component;

/**
 * desc: 提前还款相关计算类
 *
 * @author 1+7
 * @date 2024/9/12 5:01 PM
 */
@Component
public class FreeRepayServiceImpl implements IRepayCalculatorService {

  @Override
  public void calculator(RepayOrderContext repayOrderContext) {
    throw new LoanBizException(ErrorResponseEnum.REPAY_SCENE_UN_SUPPORT, "不支持的还款场景: FREE_REPAY");
  }

  @Override
  public RepayTrialType repayTrialType() {
    return RepayTrialType.FREE_REPAY;
  }
}
