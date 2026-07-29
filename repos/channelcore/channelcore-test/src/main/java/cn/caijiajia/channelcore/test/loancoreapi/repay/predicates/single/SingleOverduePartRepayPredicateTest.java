package cn.caijiajia.channelcore.test.loancoreapi.repay.predicates.single;

import cn.caijiajia.channelcoreapi.config.RepayConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import cn.caijiajia.channelcoreapi.service.repay.predicates.single.SingleOverduePartRepayPredicate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class SingleOverduePartRepayPredicateTest {

    private SingleOverduePartRepayPredicate singleOverduePartRepayPredicateUnderTest;

    @BeforeEach
    void setUp() {
        singleOverduePartRepayPredicateUnderTest = new SingleOverduePartRepayPredicate();
    }

    @Test
    void testApply() {
        // Setup
        final RepayCheckPlanBO repayCheckPlanBO = new RepayCheckPlanBO();
        repayCheckPlanBO.setStagePlanNo("stagePlanNo");
        repayCheckPlanBO.setStageNo(0);
        repayCheckPlanBO.setTotalStage(0);
        repayCheckPlanBO.setOverdueCnt(0);
        repayCheckPlanBO.setInputTotalStage(0);
        repayCheckPlanBO.setRepayAmount(10);
        repayCheckPlanBO.setAmount(10);
        repayCheckPlanBO.setUnpaidAmount(10);
        repayCheckPlanBO.setStatus("status");
        repayCheckPlanBO.setRepaymentDate(LocalDate.of(2020, 1, 1));
        repayCheckPlanBO.setRepayConfig(new RepayConfig().setSupportPartOverdueRepay(Indicator.N));

        // Run the test
        final boolean result = singleOverduePartRepayPredicateUnderTest.apply(repayCheckPlanBO);

        // Verify the results
        assertThat(result).isTrue();
    }
}
