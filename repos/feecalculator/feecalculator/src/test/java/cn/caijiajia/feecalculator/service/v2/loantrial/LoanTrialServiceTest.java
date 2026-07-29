package cn.caijiajia.feecalculator.service.v2.loantrial;

import cn.caijiajia.feecalculator.common.bo.config.LoanConfigs;
import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v2.loantrial.bizflow.LoanTrialBizFlowService;
import cn.caijiajia.feecalculator.service.v2.loantrial.bizflow.LoanTrialBizFlowSparklingService;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import org.joda.time.DateTime;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class LoanTrialServiceTest {

    @InjectMocks
    private LoanTrialService loanTrialService;

    @Mock
    private LoanTrialBizFlowService loanTrialBizFlowService;

    @Mock
    private Configs configs;

    @Mock
    private LoanTrialBizFlowSparklingService loanTrialBizFlowSparklingService;

    @Mock
    private AsyncLendTrialService asyncLendTrialService;

    @Mock
    private LogMonitorService logMonitorService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testBuildLoanTrialResp() {
        // 准备测试数据
        LoanTrialBo loanTrialBo = new LoanTrialBo();
        loanTrialBo.setPrincipal(10000);
        loanTrialBo.setCalcAnnualFeeRate(BigDecimal.valueOf(0.12));
        loanTrialBo.setTotalStage(12);
        loanTrialBo.setLendTrialScene(LendTrialSceneEnum.LEND_INCOME.name());
        loanTrialBo.setLoanConfigs(new LoanConfigs());
        loanTrialBo.setLendRule(new LendRule());

        List<TrialStagePlan> trialStagePlansAndAdjust = new ArrayList<>();
        TrialStagePlan plan1 = TrialStagePlan.builder()
                .stageNo(1)
                .principal(5000)
                .interest(100)
                .totalAmount(5100)
                .repaymentDate(new DateTime("2025-09-15").toDate())
                .build();
        TrialStagePlan plan2 = TrialStagePlan.builder()
                .stageNo(2)
                .principal(5000)
                .interest(100)
                .totalAmount(5100)
                .repaymentDate(new DateTime("2025-10-15").toDate())
                .build();
        trialStagePlansAndAdjust.add(plan1);
        trialStagePlansAndAdjust.add(plan2);

        // 执行测试
        LoanTrialResp result = loanTrialService.buildLoanTrialResp(loanTrialBo, trialStagePlansAndAdjust);

        // 验证结果
        Assert.assertNotNull(result);
        Assert.assertEquals(Integer.valueOf(10000), result.getPrincipal());
        Assert.assertEquals(Integer.valueOf(10200), result.getTotalAmount());
        Assert.assertEquals(Integer.valueOf(200), result.getTotalInterest());
    }

    @Test
    public void testCalcRealAnnualFeeRate() {
        // 准备测试数据
        List<TrialStagePlan> resultPlans = new ArrayList<>();
        TrialStagePlan plan1 = TrialStagePlan.builder()
                .stageNo(1)
                .principal(5000)
                .totalAmount(5100)
                .build();
        TrialStagePlan plan2 = TrialStagePlan.builder()
                .stageNo(2)
                .principal(5000)
                .totalAmount(5100)
                .build();
        resultPlans.add(plan1);
        resultPlans.add(plan2);

        // 执行测试
        BigDecimal result = LoanTrialService.calcRealAnnualFeeRate(resultPlans);

        // 验证结果
        Assert.assertNotNull(result);
    }

    @Test
    public void testCalcRealAnnualFeeRateWithRebateAmount() {
        // 准备测试数据
        List<TrialStagePlan> resultPlans = new ArrayList<>();
        TrialStagePlan plan1 = TrialStagePlan.builder()
                .stageNo(1)
                .principal(5000)
                .totalAmount(5100)
                .build();
        TrialStagePlan plan2 = TrialStagePlan.builder()
                .stageNo(2)
                .principal(5000)
                .totalAmount(5100)
                .build();
        resultPlans.add(plan1);
        resultPlans.add(plan2);

        // 执行测试
        BigDecimal result = LoanTrialService.calcRealAnnualFeeRateWithRebateAmount(resultPlans);

        // 验证结果
        Assert.assertNotNull(result);
    }
}