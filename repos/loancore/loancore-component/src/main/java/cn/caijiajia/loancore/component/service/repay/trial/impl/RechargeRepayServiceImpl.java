package cn.caijiajia.loancore.component.service.repay.trial.impl;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.processor.adapter.repay.RepayRechargeFunctionAdapter;
import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import cn.caijiajia.loancore.component.service.repay.trial.IRepayCalculatorService;
import cn.caijiajia.loancore.component.service.repay.trial.RepayTrialType;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 还款回灌
 */
@Component
public class RechargeRepayServiceImpl implements IRepayCalculatorService {
  @Autowired
  private RepayRechargeFunctionAdapter repayRechargeFunctionAdapter;

  @Override
  public void calculator(RepayOrderContext orderContext) {
    RepayLoanBO repayLoanBO = orderContext.getRepayLoanBO();
    ExceptionUtils.checkArgumentWithExtraMsg(CollectionUtils.isNotEmpty(repayLoanBO.getRepayTermRechargeList()),
            ErrorResponseEnum.PARAM_CHECK_FAIL_NULL,"全回灌没有传递回灌明细");
    List<TermBO> termBOS = repayRechargeFunctionAdapter.rechargeSchdAmt(orderContext);
    //本金尾差处理
    orderContext.setCurrentTermBOList(termBOS);
  }

  @Override
  public RepayTrialType repayTrialType() {
    return RepayTrialType.ALL_RECHARGE;
  }
}
