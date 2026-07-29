package cn.caijiajia.channelcore.test.loancoreapi.repay;

import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanQueryBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.loan.ILoanDelegator;
import cn.caijiajia.channelcoreapi.integration.loan.impl.HbLoanDelegator;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import com.google.common.collect.Lists;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RepayPlanQueryServiceTest {

    @Mock
    private DelegatorFactory mockDelegatorFactory;
    @Mock
    private HbLoanDelegator hbLoanDelegator;
    @Mock
    private UserService mockUserService;

    @InjectMocks
    private RepayPlanQueryService repayPlanQueryServiceUnderTest;

    @Test
    void testStageOrderListQuery() {
        // Setup
        final RepayPlanQueryBO repayPlanQueryBO = new RepayPlanQueryBO();
        repayPlanQueryBO.setChannel("channel");
        repayPlanQueryBO.setCuid("cuid");
        repayPlanQueryBO.setChannelCreditSerial("channelCreditSerial");
        repayPlanQueryBO.setChannelLoanId("channelLoanId");
        repayPlanQueryBO.setOrderStatus("orderStatus");

        when(mockDelegatorFactory.getDelegator(ILoanDelegator.class)).thenReturn(hbLoanDelegator);
        when(hbLoanDelegator.getOrdersInfo(any(),any(),any(),any())).thenReturn(Lists.newArrayList(new StageOrderBO().setOrderNo("orderNo")));

        // Run the test
        final List<StageOrderBO> result = repayPlanQueryServiceUnderTest.stageOrderListQuery(repayPlanQueryBO);

        // Verify the results
        assertThat(result.get(0).getOrderNo()).isEqualTo("orderNo");
    }

    @Test
    void testStageOrderQuery() {
        // Setup
        when(mockDelegatorFactory.getDelegator(ILoanDelegator.class)).thenReturn(null);

        // Run the test
        final StageOrderBO result = repayPlanQueryServiceUnderTest.stageOrderQuery("uid", "orderNo");

        // Verify the results
    }
}
