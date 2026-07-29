package cn.caijiajia.loancore.component.service.repay.trial.impl;

import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermWihBigDecimalBO;
import cn.caijiajia.loancore.component.mapper.RepayMapperProxy;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import cn.caijiajia.loancore.component.processor.repay.earlysettle.context.EarlySettleContext;
import cn.caijiajia.loancore.component.service.repay.trial.IRepayCalculatorService;
import cn.caijiajia.loancore.component.service.repay.trial.RepayTrialType;
import cn.caijiajia.loancore.component.util.LoanAmtReflectionUtil;
import cn.caijiajia.loancore.function.enums.processor.repay.RepayEarlySettleProcessorType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * desc: 提前结清相关计算类
 *
 * @author 1+7
 * @date 2024/9/12 5:00 PM
 */
@Component
public class EarlySettleServiceImpl implements IRepayCalculatorService {
  @Autowired
  private ProcessorChain processorChain;
  @Autowired
  private RepayMapperProxy repayMapperProxy;

  @Override
  public void calculator(RepayOrderContext orderContext) {
    EarlySettleContext context = new EarlySettleContext();
    context.setRepayOrderContext(orderContext);
    List<TermWihBigDecimalBO> termWihBigDecimalBOS = repayMapperProxy.transferFromTermBO(orderContext.getCurrentTermBOList());
    context.setTermWihBigDecimalBOS(termWihBigDecimalBOS);
    // 执行调用处理器链
    processorChain.doProcess(context, RepayEarlySettleProcessorType.getProcessorList());

    // 响应处理
    List<TermBO> currentTermBOList = context.getRepayOrderContext().getCurrentTermBOList();
    List<TermBO> postTermBOs = LoanAmtReflectionUtil.termBOFormat(currentTermBOList.stream().mapToInt(TermBO::getPrincipal).sum(), context.getTermWihBigDecimalBOS());
    context.getRepayOrderContext().setCurrentTermBOList(postTermBOs);
  }

  @Override
  public RepayTrialType repayTrialType() {
    return RepayTrialType.EARLY_SETTLE;
  }
}
