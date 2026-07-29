package cn.caijiajia.loancore.component.service.repay.trial;

import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 还款计算相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/3
 */
@Service
public interface IRepayCalculatorService {

  /**
   * 还款应还试算
   *
   * @param repayOrderContext 试算入参，单订单单模式
   * @return 试算后分期各成分应还
   */
  void calculator(RepayOrderContext repayOrderContext);

  RepayTrialType repayTrialType();

}
