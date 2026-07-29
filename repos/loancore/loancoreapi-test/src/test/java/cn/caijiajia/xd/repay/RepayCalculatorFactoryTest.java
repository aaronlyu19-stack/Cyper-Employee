package cn.caijiajia.xd.repay;

import cn.caijiajia.loancore.common.type.GuaranteeFeeCalcMethod;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayConfig;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.bo.repay.RepayTermBO;
import cn.caijiajia.loancore.component.processor.repay.context.RepayOrderContext;
import cn.caijiajia.loancore.component.service.repay.trial.IRepayCalculatorService;
import cn.caijiajia.loancore.component.service.repay.trial.RepayCalculatorFactory;
import cn.caijiajia.loancore.component.service.repay.trial.RepayTrialType;
import cn.caijiajia.loancore.config.parameter.bean.EarlySettleParameter;
import cn.caijiajia.loancore.config.parameter.bean.FeeParameter;
import cn.caijiajia.loancore.config.parameter.type.EarlySettleType;
import cn.caijiajia.xd.XdBaseTest;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class RepayCalculatorFactoryTest extends XdBaseTest {
  @Autowired
  private RepayCalculatorFactory repayCalculatorFactory;

  @Test
  public void earlySettle() {
    IRepayCalculatorService repayCalculatorService = repayCalculatorFactory.getRepayCalculatorService(RepayTrialType.EARLY_SETTLE);
    RepayOrderContext orderContext = buildRepayOrderContext();
    repayCalculatorService.calculator(orderContext);
    Assert.assertNotNull(orderContext);
  }

  public RepayOrderContext buildRepayOrderContext() {
    RepayOrderContext context = new RepayOrderContext();
    context.setLendConfig(new LendConfig().setGuarantee(Indicator.N)
        .setGuaranteeFeeCalcMethod(GuaranteeFeeCalcMethod.DIFF));
    context.setLoanBO(new LoanBO().setInterestRate(new BigDecimal("25")).setInterestDate(LocalDate.now().minusDays(5))
            .setWithdrawDate(LocalDate.now().plusMonths(1)));
    context.setRepayDay(LocalDate.now());
    context.setRepayConfig(buildRepayConfig());
    context.setCurrentTermBOList(repayInterestList());
    context.setRepayLoanBO(buildRepayLoanBO("",Lists.newArrayList(1,2,3)));
    return context;
  }

  public RepayLoanBO buildRepayLoanBO(String billNo, List<Integer> termNos) {
    RepayLoanBO loanBO = new RepayLoanBO();
    loanBO.setRecharge(Indicator.N);
    loanBO.setBillNo(billNo);
    loanBO.setRepayTermList(Lists.newArrayList());
    termNos.forEach(it-> loanBO.getRepayTermList().add(new RepayTermBO().setTermNo(it).setRepaySceneEnum(null)));
    return loanBO;
  }

  private RepayConfig buildRepayConfig() {
    return new RepayConfig()
        .setEarlySettleParameter(new EarlySettleParameter().setEarlySettleType(EarlySettleType.ORDER_RATE))
        .setEarlySettleFeeParameter(new FeeParameter());
  }

  private List<TermBO> repayInterestList() {
    List<TermBO> result = Lists.newArrayList();
    for (int i = 0; i < 3; i++) {
      result.add(TermBO.builder()
              .termNo(i + 1)
              .pmtDueDate(LocalDate.now().plusMonths(i))
              .principal(100)
              .unpaidPrincipal(100)
              .adjustPrincipal(0)
              .interest(10)
              .unpaidInterest(10)
              .adjustInterest(0)
              .build());
    }
    return result;
  }

  @Override
  protected void mock() {

  }
}
